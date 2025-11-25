package org.checkerframework.checker.handles;

import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.tree.Tree;
import org.checkerframework.checker.handles.behavior.BehaviorNode;
import org.checkerframework.checker.handles.context.Context;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.context.ParseContext;
import org.checkerframework.checker.handles.parser.LayoutParser;
import org.checkerframework.checker.handles.qual.Layout;
import org.checkerframework.checker.handles.qual.LayoutBottom;
import org.checkerframework.checker.handles.qual.Signature;
import org.checkerframework.checker.handles.qual.UnknownLayout;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.Type;
import org.checkerframework.checker.handles.util.AnnotationSupport;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.common.basetype.BaseAnnotatedTypeFactory;
import org.checkerframework.common.basetype.BaseTypeChecker;
import org.checkerframework.framework.type.AnnotatedTypeMirror;
import org.checkerframework.framework.type.ElementQualifierHierarchy;
import org.checkerframework.framework.type.QualifierHierarchy;
import org.checkerframework.framework.type.treeannotator.ListTreeAnnotator;
import org.checkerframework.framework.type.treeannotator.TreeAnnotator;
import org.checkerframework.javacutil.AnnotationBuilder;
import org.checkerframework.javacutil.AnnotationUtils;
import org.checkerframework.javacutil.TreeUtils;

import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Name;
import javax.lang.model.util.Elements;
import java.lang.annotation.Annotation;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.checkerframework.javacutil.AnnotationUtils.getElementValueArray;

public class LayoutAnnotatedTypeFactory extends BaseAnnotatedTypeFactory {
    public final ExecutableElement layoutValueMethod =
        TreeUtils.getMethod(Layout.class, "value", 0, getProcessingEnv());

    @SuppressWarnings("this-escape")
    public LayoutAnnotatedTypeFactory(BaseTypeChecker checker, boolean useFlow) {
        super(checker, useFlow);
        postInit();
    }

    @SuppressWarnings("this-escape")
    public LayoutAnnotatedTypeFactory(BaseTypeChecker checker) {
        super(checker);
        postInit();
    }

    @Override
    protected Set<Class<? extends Annotation>> createSupportedTypeQualifiers() {
        return Set.of(UnknownLayout.class, Layout.class, LayoutBottom.class);
    }

    @Override
    protected QualifierHierarchy createQualifierHierarchy() {
        return new LayoutQualifierHierarchy(this.getSupportedTypeQualifiers(), this.getElementUtils());
    }

    @Override
    protected void addComputedTypeAnnotations(Tree tree, AnnotatedTypeMirror type) {
        super.addComputedTypeAnnotations(tree, type);
        AnnotationMirror annotation = type.getAnnotation(Layout.class);
        if (annotation != null) {
            final Context context = new ParseContext(LayoutAnnotatedTypeFactory.this, tree);
            final Stream<LayoutType> accessors = AnnotationSupport.extractLayout(annotation, context);
            final AnnotationMirror replacement = AnnotationSupport.toLayoutAnnotation(accessors, context);
            type.replaceAnnotation(replacement);
        }
    }

    @Override
    protected TreeAnnotator createTreeAnnotator() {
        return new ListTreeAnnotator(new LayoutTreeAnnotator(), super.createTreeAnnotator());
    }

    class LayoutTreeAnnotator extends TreeAnnotator {

        /**
         * Create a new TreeAnnotator.
         */
        protected LayoutTreeAnnotator() {
            super(LayoutAnnotatedTypeFactory.this);
        }

        @Override
        public Void visitMethodInvocation(MethodInvocationTree node, AnnotatedTypeMirror annotatedTypeMirror) {
            return super.visitMethodInvocation(node, annotatedTypeMirror);
        }

        @Override
        public Void visitMemberSelect(MemberSelectTree node, AnnotatedTypeMirror annotatedTypeMirror) {
            String className = TreeUtils.elementFromUse(node).getEnclosingElement().toString();
            BehaviorNode<?> b = handleFieldAccess(className, node.getIdentifier(), node);
            if (b != null) {
                b.apply(new EvaluationContext(LayoutAnnotatedTypeFactory.this, annotatedTypeMirror, node));
            }
            return super.visitMemberSelect(node, annotatedTypeMirror);
        }

        private BehaviorNode<?> handleFieldAccess(String className, Name identifier, MemberSelectTree node) {
            return switch (className) {
                case "java.lang.foreign.ValueLayout" -> handleValueLayoutFields(identifier.toString(), node);
                default -> null;
            };
        }

        private BehaviorNode<?> handleValueLayoutFields(String identifier, MemberSelectTree node) {
            return null;
        }
    }

    class LayoutQualifierHierarchy extends ElementQualifierHierarchy {

        protected LayoutQualifierHierarchy(
            final Collection<Class<? extends Annotation>> qualifierClasses,
            final Elements elements) {
            super(qualifierClasses, elements, LayoutAnnotatedTypeFactory.this);
        }

        @Override
        protected boolean isSubtypeQualifiers(final AnnotationMirror subQualifier,
                                              final AnnotationMirror superQualifier) {
            if (AnnotationUtils.areSame(subQualifier, superQualifier)
                || areSameByClass(superQualifier, UnknownLayout.class)
                || areSameByClass(subQualifier, LayoutBottom.class)) {
                return true;
            }
            if (areSameByClass(subQualifier, UnknownLayout.class)
                || areSameByClass(superQualifier, LayoutBottom.class)) {
                return false;
            }

            var context = new ParseContext(LayoutAnnotatedTypeFactory.this, getVisitorTreePath().getLeaf());
            List<? extends Type> sub = AnnotationSupport.extractType(subQualifier, context).toList();
            List<? extends Type> sup = AnnotationSupport.extractType(superQualifier, context).toList();

            for (Type subT : sub) {
                for (Type supT : sup) {
                    if (!subT.isSubtype(supT, types)) {
                        return false;
                    }
                }
            }
            return true;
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
                    case "org.checkerframework.checker.handles.qual.Layout" -> {
                        final List<String> s1 = getElementValueArray(qualifier1, layoutValueMethod, String.class);
                        final List<String> s2 = getElementValueArray(qualifier2, layoutValueMethod, String.class);
                        final var context =
                            new EvaluationContext(LayoutAnnotatedTypeFactory.this, null,
                                getVisitorTreePath().getLeaf());
                        final List<String> combined = Stream.concat(s1.stream(), s2.stream())
                            .map(s -> LayoutParser.INSTANCE.parse(s, context))
                            .map(LayoutType::toString)
                            .distinct()
                            .toList();
                        yield new AnnotationBuilder(getProcessingEnv(), Layout.class)
                            .setValue(layoutValueMethod, combined)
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
