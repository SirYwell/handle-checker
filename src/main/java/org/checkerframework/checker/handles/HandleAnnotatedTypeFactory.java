package org.checkerframework.checker.handles;

import com.sun.source.tree.AnnotationTree;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.LambdaExpressionTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Tree;
import org.checkerframework.checker.handles.context.ParseContext;
import org.checkerframework.checker.handles.qual.Accessor;
import org.checkerframework.checker.handles.qual.BottomHandle;
import org.checkerframework.checker.handles.qual.Interpretable;
import org.checkerframework.checker.handles.qual.Signature;
import org.checkerframework.checker.handles.qual.UnknownHandle;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.type.Type;
import org.checkerframework.checker.handles.util.AnnotationSupport;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.common.basetype.BaseTypeChecker;
import org.checkerframework.common.reflection.qual.ClassVal;
import org.checkerframework.common.value.qual.BoolVal;
import org.checkerframework.common.value.qual.IntVal;
import org.checkerframework.common.value.qual.StringVal;
import org.checkerframework.dataflow.cfg.UnderlyingAST;
import org.checkerframework.framework.flow.CFAbstractAnalysis;
import org.checkerframework.framework.type.AnnotatedTypeMirror;
import org.checkerframework.framework.type.ElementQualifierHierarchy;
import org.checkerframework.framework.type.GenericAnnotatedTypeFactory;
import org.checkerframework.framework.type.QualifierHierarchy;
import org.checkerframework.framework.type.treeannotator.ListTreeAnnotator;
import org.checkerframework.framework.type.treeannotator.TreeAnnotator;
import org.checkerframework.framework.type.typeannotator.ListTypeAnnotator;
import org.checkerframework.framework.type.typeannotator.TypeAnnotator;
import org.checkerframework.javacutil.AnnotationBuilder;
import org.checkerframework.javacutil.AnnotationUtils;
import org.checkerframework.javacutil.TreeUtils;
import org.checkerframework.org.plumelib.util.IPair;

import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.util.Elements;
import java.lang.annotation.Annotation;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Stream;

@SuppressWarnings("this-escape")
public class HandleAnnotatedTypeFactory
    extends GenericAnnotatedTypeFactory<HandleValue, HandleStore, HandleTransfer, HandleAnalysis> {
    public final ExecutableElement signatureValueMethod =
        TreeUtils.getMethod(Signature.class, "value", 0, getProcessingEnv());
    public final ExecutableElement accessorValueMethod =
        TreeUtils.getMethod(Accessor.class, "value", 0, getProcessingEnv());
    public final ExecutableElement classValValueMethod =
        TreeUtils.getMethod(ClassVal.class, "value", 0, getProcessingEnv());
    public final ExecutableElement intValValueMethod =
        TreeUtils.getMethod(IntVal.class, "value", 0, getProcessingEnv());
    public final ExecutableElement boolValValueMethod =
        TreeUtils.getMethod(BoolVal.class, "value", 0, getProcessingEnv());
    public final ExecutableElement stringValValueMethod =
        TreeUtils.getMethod(StringVal.class, "value", 0, getProcessingEnv());

    protected final AnnotationMirror unknownHandle =
        AnnotationBuilder.fromClass(elements, UnknownHandle.class);

    protected final AnnotationMirror handleBottom =
        AnnotationBuilder.fromClass(elements, BottomHandle.class);

    private final Deque<HandleAnalysis> additionalAnalysisStack = new ArrayDeque<>();
    private final Set<ExecutableElement> cycleDetection = new HashSet<>();
    private boolean active = true;

    boolean addAnalysis(HandleAnalysis analysis, ExecutableElement method) {
        if (this.cycleDetection.contains(method)) {
            return false;
        }
        this.cycleDetection.add(method);
        this.additionalAnalysisStack.push(analysis);
        return true;
    }

    HandleAnalysis removeAnalysis(ExecutableElement method) {
        this.cycleDetection.remove(method);
        return this.additionalAnalysisStack.pop();
    }

    public HandleAnnotatedTypeFactory(final BaseTypeChecker checker, final boolean useFlow) {
        super(checker, useFlow);
        postInit();
    }

    public HandleAnnotatedTypeFactory(final BaseTypeChecker checker) {
        super(checker);
        postInit();
    }

    @Override
    protected Set<Class<? extends Annotation>> createSupportedTypeQualifiers() {
        return Set.of(UnknownHandle.class, Signature.class, Accessor.class, BottomHandle.class);
    }

    @Override
    protected void analyze(
        Queue<IPair<ClassTree, HandleStore>> classQueue,
        Queue<IPair<LambdaExpressionTree, HandleStore>> lambdaQueue,
        UnderlyingAST ast,
        List<CFAbstractAnalysis.FieldInitialValue<HandleValue>> fieldValues,
        ClassTree currentClass,
        boolean isInitializationCode,
        boolean updateInitializationStore,
        boolean isStatic,
        @Nullable HandleStore capturedStore
    ) {
        boolean oldActive = this.active;
        boolean setInactive = false;
        if (ast.getKind() == UnderlyingAST.Kind.METHOD) {
            MethodTree method = ((UnderlyingAST.CFGMethod) ast).getMethod();
            for (AnnotationTree annotation : method.getModifiers().getAnnotations()) {
                AnnotationMirror am = TreeUtils.annotationFromAnnotationTree(annotation);
                if (AnnotationUtils.areSameByName(am, Interpretable.class.getName())) {
                    setInactive = true;
                    break;
                }
            }
        }
        if (setInactive) {
            this.active = false;
        }
        super.analyze(
            classQueue,
            lambdaQueue,
            ast,
            fieldValues,
            currentClass,
            isInitializationCode,
            updateInitializationStore,
            isStatic,
            capturedStore
        );
        this.active = oldActive;
    }

    @Override
    protected void addComputedTypeAnnotations(final Tree tree, final AnnotatedTypeMirror type) {
        if (!this.active) {
            return;
        }
        boolean shouldCacheOld = this.shouldCache;
        if (!this.additionalAnalysisStack.isEmpty()) {
            this.shouldCache = false;
        }
        try {
            super.addComputedTypeAnnotations(tree, type);
        } finally {
            this.shouldCache = shouldCacheOld;
        }
        AnnotationMirror annotation = type.getAnnotation(Signature.class);
        if (annotation != null) {
            final var context = new ParseContext(this, tree);
            final Stream<SignatureType> accessors = AnnotationSupport.extractSignature(annotation, context);
            final AnnotationMirror replacement = AnnotationSupport.toSignatureAnnotation(accessors, context);
            type.replaceAnnotation(replacement);
        }
        annotation = type.getAnnotation(Accessor.class);
        if (annotation != null) {
            final var context = new ParseContext(this, tree);
            final Stream<AccessorType> accessors = AnnotationSupport.extractAccessor(annotation, context);
            final AnnotationMirror replacement = AnnotationSupport.toAccessorAnnotation(accessors, context);
            type.replaceAnnotation(replacement);
        }
    }

    @Override
    public @Nullable HandleValue getInferredValueFor(final Tree tree) {
        if (this.additionalAnalysisStack.isEmpty()) {
            return super.getInferredValueFor(tree);
        }
        return this.additionalAnalysisStack.peek().getValue(tree);
    }

    @Override
    public HandleTransfer createFlowTransferFunction(
        final CFAbstractAnalysis<HandleValue, HandleStore, HandleTransfer> analysis) {
        return new HandleTransfer((HandleAnalysis) analysis);
    }

    @Override
    protected TreeAnnotator createTreeAnnotator() {
        return new ListTreeAnnotator(new HandlesTreeAnnotator(this), super.createTreeAnnotator());
    }

    @Override
    protected TypeAnnotator createTypeAnnotator() {
        return new ListTypeAnnotator(new HandlesTypeAnnotator(), super.createTypeAnnotator());
    }

    @Override
    protected QualifierHierarchy createQualifierHierarchy() {
        return new SignatureQualifierHierarchy(this.getSupportedTypeQualifiers(), this.getElementUtils());
    }

    // TODO is this needed?
    class HandlesTypeAnnotator extends TypeAnnotator {

        protected HandlesTypeAnnotator() {
            super(HandleAnnotatedTypeFactory.this);
        }
    }

    class SignatureQualifierHierarchy extends ElementQualifierHierarchy {

        protected SignatureQualifierHierarchy(
            final Collection<Class<? extends Annotation>> qualifierClasses,
            final Elements elements) {
            super(qualifierClasses, elements, HandleAnnotatedTypeFactory.this);
        }

        @Override
        protected boolean isSubtypeQualifiers(final AnnotationMirror subQualifier,
                                              final AnnotationMirror superQualifier) {
            if (AnnotationUtils.areSame(subQualifier, superQualifier)
                || areSameByClass(superQualifier, UnknownHandle.class)
                || areSameByClass(subQualifier, BottomHandle.class)) {
                return true;
            }
            if (areSameByClass(subQualifier, UnknownHandle.class)
                || areSameByClass(superQualifier, BottomHandle.class)) {
                return false;
            }

            var context = new ParseContext(HandleAnnotatedTypeFactory.this, getVisitorTreePath().getLeaf());
            List<? extends Type> sub = AnnotationSupport.extractType(subQualifier, context).toList();
            List<? extends Type> sup = AnnotationSupport.extractType(superQualifier, context).toList();

            outer: for (Type subT : sub) {
                for (Type supT : sup) {
                    if (subT.isSubtype(supT, types)) {
                        continue outer;
                    }
                }
                return false;
            }
            return true;
        }

        @Override
        protected @Nullable AnnotationMirror leastUpperBoundQualifiers(final AnnotationMirror qualifier1,
                                                                       final AnnotationMirror qualifier2) {
            if (!AnnotationUtils.areSameByName(getTopAnnotation(qualifier1), getTopAnnotation(qualifier1))) {
                return null;
            } else if (isSubtypeQualifiers(qualifier1, qualifier2)) {
                return qualifier2;
            } else if (isSubtypeQualifiers(qualifier2, qualifier1)) {
                return qualifier1;
            }
            final String n1 = AnnotationUtils.annotationName(qualifier1);
            final String n2 = AnnotationUtils.annotationName(qualifier2);
            if (n1.equals(n2)) {
                var context = new ParseContext(HandleAnnotatedTypeFactory.this, getVisitorTreePath().getLeaf());
                return AnnotationSupport.union(qualifier1, qualifier2, context);
            }
            return null;
        }

        @Override
        protected @Nullable AnnotationMirror greatestLowerBoundQualifiers(final AnnotationMirror qualifier1,
                                                                          final AnnotationMirror qualifier2) {
            if (!AnnotationUtils.areSameByName(getTopAnnotation(qualifier1), getTopAnnotation(qualifier1))) {
                return null;
            } else if (isSubtypeQualifiers(qualifier1, qualifier2)) {
                return qualifier2;
            } else if (isSubtypeQualifiers(qualifier2, qualifier1)) {
                return qualifier1;
            }
            final String n1 = AnnotationUtils.annotationName(qualifier1);
            final String n2 = AnnotationUtils.annotationName(qualifier2);
            if (n1.equals(n2)) {
                var context = new ParseContext(HandleAnnotatedTypeFactory.this, getVisitorTreePath().getLeaf());
                return AnnotationSupport.intersection(qualifier1, qualifier2, BottomHandle.class, context);
            }
            return null;
        }
    }
}
