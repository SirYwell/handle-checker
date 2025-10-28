package org.checkerframework.checker.handles;

import java.lang.annotation.Annotation;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.util.Elements;

import com.sun.source.tree.Tree;
import org.checkerframework.checker.handles.context.Context;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.context.ParseContext;
import org.checkerframework.checker.handles.parser.AccessorParser;
import org.checkerframework.checker.handles.parser.SignatureParser;
import org.checkerframework.checker.handles.qual.Accessor;
import org.checkerframework.checker.handles.qual.HandleBottom;
import org.checkerframework.checker.handles.qual.Signature;
import org.checkerframework.checker.handles.qual.UnknownHandle;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.AnnotationSupport;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.common.basetype.BaseTypeChecker;
import org.checkerframework.common.reflection.qual.ClassVal;
import org.checkerframework.common.value.qual.BoolVal;
import org.checkerframework.common.value.qual.IntVal;
import org.checkerframework.common.value.qual.StringVal;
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

import static org.checkerframework.javacutil.AnnotationUtils.getElementValueArray;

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
        AnnotationBuilder.fromClass(elements, HandleBottom.class);

    private final Deque<HandleAnalysis> additionalAnalysisStack = new ArrayDeque<>();
    private final Set<ExecutableElement> cycleDetection = new HashSet<>();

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
        return Set.of(UnknownHandle.class, Signature.class, Accessor.class, HandleBottom.class);
    }

    @Override
    protected void addComputedTypeAnnotations(final Tree tree, final AnnotatedTypeMirror type) {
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
            final Context context = new ParseContext(this, tree);
            final Stream<SignatureType> accessors = AnnotationSupport.extractSignature(annotation, context);
            final AnnotationMirror replacement = AnnotationSupport.toSignatureAnnotation(accessors, context);
            type.replaceAnnotation(replacement);
        }
        annotation = type.getAnnotation(Accessor.class);
        if (annotation != null) {
            final Context context = new ParseContext(this, tree);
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
        return this.additionalAnalysisStack.getLast().getValue(tree);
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

    protected @NonNull Stream<SignatureType> toSignature(final Tree node, final AnnotatedTypeMirror type,
                                                         final AnnotationMirror annotation) {
        final EvaluationContext context = new EvaluationContext(HandleAnnotatedTypeFactory.this, type, node);
        final List<String> raw = getElementValueArray(annotation, signatureValueMethod, String.class);
        return raw.stream()
            .map(value -> SignatureParser.INSTANCE.parse(value, context));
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
                || areSameByClass(subQualifier, HandleBottom.class)) {
                return true;
            }
            if (areSameByClass(subQualifier, UnknownHandle.class)
                || areSameByClass(superQualifier, HandleBottom.class)) {
                return false;
            }

            if (areSameByClass(subQualifier, Signature.class) && areSameByClass(superQualifier, Signature.class)) {
                final List<String> sub = getElementValueArray(subQualifier, signatureValueMethod, String.class);
                final List<String> sup = getElementValueArray(superQualifier, signatureValueMethod, String.class);
                final EvaluationContext context =
                    new EvaluationContext(HandleAnnotatedTypeFactory.this, null, getVisitorTreePath().getLeaf());
                final List<SignatureType> subSig = sub.stream().map(s -> SignatureParser.INSTANCE.parse(s, context))
                    .toList();
                final List<SignatureType> supSig = sup.stream().map(s -> SignatureParser.INSTANCE.parse(s, context))
                    .toList();
                for (final SignatureType subtype : subSig) {
                    for (final SignatureType supertype : supSig) {
                        if (!subtype.isSubtype(supertype, types)) {
                            return false;
                        }
                    }
                }
                return true;
            } else if (areSameByClass(subQualifier, Accessor.class) && areSameByClass(superQualifier, Accessor.class)) {
                final List<String> sub = getElementValueArray(subQualifier, accessorValueMethod, String.class);
                final List<String> sup = getElementValueArray(superQualifier, accessorValueMethod, String.class);
                final EvaluationContext context =
                    new EvaluationContext(HandleAnnotatedTypeFactory.this, null, getVisitorTreePath().getLeaf());
                final List<AccessorType> subSig = sub.stream().map(s -> AccessorParser.INSTANCE.parse(s, context))
                    .toList();
                final List<AccessorType> supSig = sup.stream().map(s -> AccessorParser.INSTANCE.parse(s, context))
                    .toList();
                for (final AccessorType subtype : subSig) {
                    for (final AccessorType supertype : supSig) {
                        if (!subtype.isSubtype(supertype, types)) {
                            return false;
                        }
                    }
                }
                return true;
            }
            return false;
        }

        @Override
        protected @Nullable AnnotationMirror leastUpperBoundQualifiers(final AnnotationMirror qualifier1,
                                                                       final AnnotationMirror qualifier2) {
            if (!AnnotationUtils.areSameByName(getTopAnnotation(qualifier1), getTopAnnotation(qualifier1))) {
                return null;
            } else if (isSubtypeQualifiers(qualifier1, qualifier2)) {
                return qualifier1;
            } else if (isSubtypeQualifiers(qualifier2, qualifier1)) {
                return qualifier2;
            }
            final String n1 = AnnotationUtils.annotationName(qualifier1);
            final String n2 = AnnotationUtils.annotationName(qualifier2);
            if (n1.equals(n2)) {
                return switch (n1) {
                    case "org.checkerframework.checker.handles.qual.Signature" -> {
                        final List<String> s1 = getElementValueArray(qualifier1, signatureValueMethod, String.class);
                        final List<String> s2 = getElementValueArray(qualifier2, signatureValueMethod, String.class);
                        final EvaluationContext context =
                            new EvaluationContext(HandleAnnotatedTypeFactory.this, null,
                                getVisitorTreePath().getLeaf());
                        final List<String> combined = Stream.concat(s1.stream(), s2.stream())
                            .map(s -> SignatureParser.INSTANCE.parse(s, context))
                            .map(SignatureType::toString)
                            .distinct()
                            .toList();
                        yield new AnnotationBuilder(getProcessingEnv(), Signature.class)
                            .setValue(signatureValueMethod, combined)
                            .build();
                    }
                    case "org.checkerframework.checker.handles.qual.Accessor" -> {
                        final List<String> s1 = getElementValueArray(qualifier1, accessorValueMethod, String.class);
                        final List<String> s2 = getElementValueArray(qualifier2, accessorValueMethod, String.class);
                        final EvaluationContext context =
                            new EvaluationContext(HandleAnnotatedTypeFactory.this, null,
                                getVisitorTreePath().getLeaf());
                        final List<String> combined = Stream.concat(s1.stream(), s2.stream())
                            .map(s -> AccessorParser.INSTANCE.parse(s, context))
                            .map(AccessorType::toString)
                            .distinct()
                            .toList();
                        yield new AnnotationBuilder(getProcessingEnv(), Accessor.class)
                            .setValue(signatureValueMethod, combined)
                            .build();
                    }
                    default -> null;
                };
            }
            throw new UnsupportedOperationException("not implemented");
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
            throw new UnsupportedOperationException("not implemented");
        }
    }
}
