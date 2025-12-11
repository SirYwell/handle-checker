package org.checkerframework.checker.handles;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Elements;
import javax.lang.model.util.Types;

import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.MethodTree;
import org.checkerframework.checker.handles.behavior.WithInvokeBehaviorNode;
import org.checkerframework.checker.handles.behavior.WithInvokeExactBehaviorNode;
import org.checkerframework.checker.handles.context.ParseContext;
import org.checkerframework.checker.handles.qual.Accessor;
import org.checkerframework.checker.handles.qual.Interpretable;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.util.AnnotationSupport;
import org.checkerframework.checker.handles.util.InterpretableCache;
import org.checkerframework.checker.handles.util.JavacSupport;
import org.checkerframework.checker.handles.util.JavacSupport.WithCU;
import org.checkerframework.common.basetype.BaseTypeChecker;
import org.checkerframework.dataflow.analysis.RegularTransferResult;
import org.checkerframework.dataflow.analysis.TransferInput;
import org.checkerframework.dataflow.analysis.TransferResult;
import org.checkerframework.dataflow.cfg.ControlFlowGraph;
import org.checkerframework.dataflow.cfg.UnderlyingAST;
import org.checkerframework.dataflow.cfg.builder.CFGBuilder;
import org.checkerframework.dataflow.cfg.node.LocalVariableNode;
import org.checkerframework.dataflow.cfg.node.MethodInvocationNode;
import org.checkerframework.dataflow.cfg.node.ReturnNode;
import org.checkerframework.dataflow.expression.JavaExpression;
import org.checkerframework.dataflow.util.NodeUtils;
import org.checkerframework.framework.flow.CFAbstractTransfer;
import org.checkerframework.framework.flow.CFAbstractValue;
import org.checkerframework.javacutil.AnnotationUtils;
import org.checkerframework.javacutil.ElementUtils;
import org.checkerframework.javacutil.TreeUtils;
import org.checkerframework.javacutil.TypesUtils;

public class HandleTransfer extends CFAbstractTransfer<HandleValue, HandleStore, HandleTransfer> {
    private final ExecutableElement hasInvokeExactBehavior;

    public HandleTransfer(
        final HandleAnalysis analysis) {
        super(analysis);
        final ProcessingEnvironment env = analysis.getEnv();
        this.hasInvokeExactBehavior =
            TreeUtils.getMethodOrNull("java.lang.invoke.VarHandle", "hasInvokeExactBehavior", 0, env);
    }

    @Override
    public TransferResult<HandleValue, HandleStore> visitMethodInvocation(final MethodInvocationNode n,
                                                                          final TransferInput<HandleValue, HandleStore> in) {
        final TransferResult<HandleValue, HandleStore> result = super.visitMethodInvocation(n, in);
        if (NodeUtils.isMethodInvocation(n, this.hasInvokeExactBehavior, analysis.getEnv())) {
            final JavaExpression targetExpr = JavaExpression.fromNode(n.getTarget().getReceiver());
            final HandleValue value = in.getRegularStore().getValue(targetExpr);
            if (value == null) {
                return result;
            }
            final AnnotationMirror annotationByClass =
                AnnotationUtils.getAnnotationByClass(value.getAnnotations(), Accessor.class);
            final ParseContext context = new ParseContext(getTypeFactory(), n.getTree());
            final List<AccessorType> accessorTypes = AnnotationSupport.extractAccessor(annotationByClass, context)
                .toList();
            final long exactTypes = accessorTypes.stream().filter(AccessorType::exact).count();
            boolean allExact = exactTypes == accessorTypes.size();
            boolean allInexact = exactTypes == 0;
            final HandleValue exact = allInexact
                ? analysis.createSingleAnnotationValue(getTypeFactory().handleBottom, value.getUnderlyingType())
                : analysis.createSingleAnnotationValue(
                AnnotationSupport.toAccessorAnnotation(
                    accessorTypes.stream().map(WithInvokeExactBehaviorNode::makeExact),
                    context),
                value.getUnderlyingType()
            );
            final HandleValue inexact = allExact
                ? analysis.createSingleAnnotationValue(getTypeFactory().handleBottom, value.getUnderlyingType())
                : analysis.createSingleAnnotationValue(
                AnnotationSupport.toAccessorAnnotation(accessorTypes.stream().map(WithInvokeBehaviorNode::makeInexact),
                    context),
                value.getUnderlyingType()
            );
            result.getThenStore().insertValue(targetExpr, exact);
            result.getElseStore().insertValue(targetExpr, inexact);
        } else {
            return interpretMethod(n, result);
        }
        return result;
    }

    private TransferResult<HandleValue, HandleStore> interpretMethod(
        final MethodInvocationNode n,
        final TransferResult<HandleValue, HandleStore> result) {
        if (n.getTree() == null) {
            return result;
        }
        BaseTypeChecker checker = getTypeFactory().getChecker();
        ExecutableElement methodElement = TreeUtils.elementFromUse(n.getTree());
        if (methodElement.getAnnotation(Interpretable.class) == null) {
            return result;
        }
        if (!ElementUtils.isElementFromSourceCode(methodElement)) {
            return result; // let's not dig into it if code is not present at compile-time
        }
        if (unrelatedReturnType(methodElement)) {
            checker.reportWarning(n.getTree(), "interpretable.unrelated");
            return result;
        }
        InterpretableCache.InterpretableMethodState state = getTypeFactory().interpretableCache.getOrCreate(methodElement);
        if (!(state instanceof InterpretableCache.PresentMethodState(MethodTree mt, ClassTree ct, _, CompilationUnitTree cu))) {
            return result;
        }
        // TODO move check somewhere else
        if (!mt.getModifiers().getFlags().contains(Modifier.STATIC)) {
            return result;
        }
        List<HandleValue> returnValues = new ArrayList<>();
        final HandleAnalysis handleAnalysis =
            new HandleAnalysis(checker, getTypeFactory()) {
                @Override
                public void onReturn(final ReturnNode n, final TransferResult<HandleValue, HandleStore> p) {
                    returnValues.add(getValue(n.getResult()));
                }

                @Override
                public void updateInitialStore(final HandleStore store, final List<LocalVariableNode> parameters) {
                    for (int i = 0; i < parameters.size(); i++) {
                        final LocalVariableNode parameter = parameters.get(i);
                        final JavaExpression expr = JavaExpression.fromNode(parameter);
                        // use value of outer analysis
                        store.insertValue(expr, analysis.getValue(n.getArgument(i)));
                    }
                }
            };
        if (!getTypeFactory().addAnalysis(handleAnalysis, methodElement)) {
            checker.reportWarning(n.getTree(), "interpretable.cycle");
            return result;
        }
        ControlFlowGraph cfg = CFGBuilder.build(cu, mt, ct, getTypeFactory().getProcessingEnv());
        handleAnalysis.performAnalysis(cfg);
        if (handleAnalysis != getTypeFactory().removeAnalysis(methodElement)) {
            throw new IllegalStateException("inconsistent analysis stack");
        }
        return new RegularTransferResult<>(
            returnValues.stream().reduce(CFAbstractValue::greatestLowerBound).orElseThrow(),
            result.getRegularStore());
    }

    private boolean unrelatedReturnType(ExecutableElement methodElement) {
        TypeMirror returnType = methodElement.getReturnType();
        Elements elements = getTypeFactory().getElementUtils();
        Types types = getTypeFactory().types;
        TypeMirror vhType = elements.getTypeElement("java.lang.invoke.VarHandle").asType();
        TypeMirror mhType = elements.getTypeElement("java.lang.invoke.MethodHandle").asType();
        TypeMirror mtType = elements.getTypeElement("java.lang.invoke.MethodType").asType();
        return !types.isSameType(returnType, vhType)
            && !types.isSameType(returnType, mhType)
            && !types.isSameType(returnType, mtType);
    }

    @Override
    public TransferResult<HandleValue, HandleStore> visitReturn(final ReturnNode n,
                                                                final TransferInput<HandleValue, HandleStore> p) {
        final TransferResult<HandleValue, HandleStore> result = super.visitReturn(n, p);
        ((HandleAnalysis) analysis).onReturn(n, result);
        return result;
    }

    @Override
    public HandleStore initialStore(final UnderlyingAST underlyingAST, final List<LocalVariableNode> parameters) {
        final HandleStore handleStore = super.initialStore(underlyingAST, parameters);
        ((HandleAnalysis) analysis).updateInitialStore(handleStore, parameters);
        return handleStore;
    }

    HandleAnnotatedTypeFactory getTypeFactory() {
        return (HandleAnnotatedTypeFactory) analysis.getTypeFactory();
    }
}
