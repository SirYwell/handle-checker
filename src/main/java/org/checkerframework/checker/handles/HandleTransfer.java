package org.checkerframework.checker.handles;

import java.util.List;
import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.TypeElement;

import com.sun.source.tree.ClassTree;
import com.sun.source.tree.MethodTree;
import org.checkerframework.checker.handles.behavior.WithInvokeBehaviorNode;
import org.checkerframework.checker.handles.behavior.WithInvokeExactBehaviorNode;
import org.checkerframework.checker.handles.context.ParseContext;
import org.checkerframework.checker.handles.qual.Accessor;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.util.AnnotationSupport;
import org.checkerframework.dataflow.analysis.AnalysisResult;
import org.checkerframework.dataflow.analysis.TransferInput;
import org.checkerframework.dataflow.analysis.TransferResult;
import org.checkerframework.dataflow.cfg.builder.CFGBuilder;
import org.checkerframework.dataflow.cfg.node.MethodInvocationNode;
import org.checkerframework.dataflow.expression.JavaExpression;
import org.checkerframework.dataflow.util.NodeUtils;
import org.checkerframework.framework.flow.CFAbstractTransfer;
import org.checkerframework.javacutil.AnnotationUtils;
import org.checkerframework.javacutil.TreeUtils;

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
            final HandleAnalysis handleAnalysis =
                new HandleAnalysis(this.getTypeFactory().getChecker(), getTypeFactory());
            final MethodTree methodTree =
                getTypeFactory().getTreeUtils().getTree(TreeUtils.elementFromUse(n.getTree()));
            if (methodTree == null) {
                return result;
            }
            final ClassTree classTree = getTypeFactory().getTreeUtils().getTree(
                (TypeElement) TreeUtils.elementFromUse(n.getTree()).getEnclosingElement());
            TreeUtils.elementFromUse(n.getTree()).getEnclosingElement();
            handleAnalysis.performAnalysis(CFGBuilder.build(n.getTreePath().getCompilationUnit(), methodTree, classTree,
                getTypeFactory().getProcessingEnv()));
            final AnalysisResult<HandleValue, HandleStore> result1 = handleAnalysis.getResult();
            for (final var returnStatementStore : handleAnalysis.getReturnStatementStores()) {
                int I = 3;

            }
        }
        return result;
    }

    HandleAnnotatedTypeFactory getTypeFactory() {
        return (HandleAnnotatedTypeFactory) analysis.getTypeFactory();
    }
}
