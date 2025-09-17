package org.checkerframework.checker.handles;

import java.lang.annotation.Annotation;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.AnnotationValue;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.util.Elements;

import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.MethodInvocationTree;
import org.checkerframework.checker.handles.behavior.BehaviorNode;
import org.checkerframework.checker.handles.behavior.ClassNode;
import org.checkerframework.checker.handles.behavior.EvaluationContext;
import org.checkerframework.checker.handles.behavior.IdentityNode;
import org.checkerframework.checker.handles.qual.HandleMethod;
import org.checkerframework.checker.handles.qual.Signature;
import org.checkerframework.checker.handles.qual.SignatureBottom;
import org.checkerframework.checker.handles.qual.UnknownSignature;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.common.basetype.BaseAnnotatedTypeFactory;
import org.checkerframework.common.basetype.BaseTypeChecker;
import org.checkerframework.common.reflection.ClassValChecker;
import org.checkerframework.common.reflection.qual.ClassVal;
import org.checkerframework.framework.type.AnnotatedTypeMirror;
import org.checkerframework.framework.type.ElementQualifierHierarchy;
import org.checkerframework.framework.type.QualifierHierarchy;
import org.checkerframework.framework.type.treeannotator.TreeAnnotator;
import org.checkerframework.javacutil.AnnotationBuilder;
import org.checkerframework.javacutil.AnnotationUtils;
import org.checkerframework.javacutil.TreeUtils;

import static org.checkerframework.javacutil.AnnotationUtils.getElementValueArray;

public class HandlesAnnotatedTypeFactory extends BaseAnnotatedTypeFactory {
    protected final AnnotationMirror HANDLES_TOP =
        AnnotationBuilder.fromClass(elements, UnknownSignature.class);
    private final ExecutableElement receiverMethod =
        TreeUtils.getMethod(HandleMethod.class, "receiver", 0, getProcessingEnv());
    private final ExecutableElement classValValueMethod =
        TreeUtils.getMethod(ClassVal.class, "value", 0, getProcessingEnv());
    private final ExecutableElement signatureValueMethod =
        TreeUtils.getMethod(Signature.class, "value", 0, getProcessingEnv());

    public HandlesAnnotatedTypeFactory(final BaseTypeChecker checker, final boolean useFlow) {
        super(checker, useFlow);
        postInit();
    }

    public HandlesAnnotatedTypeFactory(final BaseTypeChecker checker) {
        super(checker);
        postInit();
    }

    @Override
    protected TreeAnnotator createTreeAnnotator() {
        return new HandlesTreeAnnotator();
    }

    @Override
    protected QualifierHierarchy createQualifierHierarchy() {
        return new SignatureQualifierHierarchy(this.getSupportedTypeQualifiers(), this.getElementUtils());
    }

    private class HandlesTreeAnnotator extends TreeAnnotator {

        protected HandlesTreeAnnotator() {
            super(HandlesAnnotatedTypeFactory.this);
        }

        @Override
        public Void visitMethodInvocation(final MethodInvocationTree node,
                                          final AnnotatedTypeMirror annotatedTypeMirror) {
            final AnnotationMirror annotation = getDeclAnnotation(TreeUtils.elementFromUse(node), HandleMethod.class);
            if (annotation == null) {
                return null;
            }
            String receiver = AnnotationUtils.getElementValue(annotation, receiverMethod, String.class);
            final BehaviorNode b = handleMethodCall(receiver, node);
            if (b == null) {
                return null;
            }
            b.evaluate(new EvaluationContext(getProcessingEnv(), annotatedTypeMirror));
            return super.visitMethodInvocation(node, annotatedTypeMirror);
        }

        private BehaviorNode handleMethodCall(final String receiver, final MethodInvocationTree node) {
            if (!(node.getMethodSelect() instanceof MemberSelectTree mst)) {
                return null;
            }
            final String identifier = mst.getIdentifier().toString();
            return switch (receiver) {
                case "MethodHandles" -> handleMethodHandlesMethod(identifier, node);
                default -> null;
            };
        }

        private BehaviorNode handleMethodHandlesMethod(final String identifier, final MethodInvocationTree node) {
            return switch (identifier) {
                case "identity" -> new IdentityNode(extractClassArgument(node.getArguments(), 0));
                default -> null;
            };
        }

        private ClassNode extractClassArgument(final List<? extends ExpressionTree> arguments, final int index) {
            final ExpressionTree expressionTree = arguments.get(index);
            final var classValATF = getTypeFactoryOfSubchecker(ClassValChecker.class);
            final AnnotatedTypeMirror type = classValATF.getAnnotatedType(expressionTree);
            final AnnotationMirror annotation = type.getAnnotation(ClassVal.class);
            if (annotation == null) {
                return null;
            }
            final List<ClassType> classTypes =
                getElementValueArray(annotation, classValValueMethod, String.class)
                    .stream().map(ClassType::new)
                    .toList();
            return new ClassNode(classTypes);
        }
    }

    class SignatureQualifierHierarchy extends ElementQualifierHierarchy {

        /**
         * Creates a ElementQualifierHierarchy from the given classes.
         *
         * @param qualifierClasses classes of annotations that are the qualifiers for this hierarchy
         * @param elements         element utils
         */
        protected SignatureQualifierHierarchy(
            final Collection<Class<? extends Annotation>> qualifierClasses,
            final Elements elements) {
            super(qualifierClasses, elements, HandlesAnnotatedTypeFactory.this);
        }

        @Override
        protected boolean isSubtypeQualifiers(final AnnotationMirror subQualifier,
                                              final AnnotationMirror superQualifier) {
            if (AnnotationUtils.areSame(subQualifier, superQualifier)
                || areSameByClass(superQualifier, UnknownSignature.class)
                || areSameByClass(subQualifier, SignatureBottom.class)) {
                return true;
            }
            if (areSameByClass(subQualifier, UnknownSignature.class)
                || areSameByClass(superQualifier, SignatureBottom.class)) {
                return false;
            }

            final List<String> sub = getElementValueArray(subQualifier, signatureValueMethod, String.class);
            final List<String> sup = getElementValueArray(superQualifier, signatureValueMethod, String.class);

            return new HashSet<>(sup).containsAll(sub);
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
