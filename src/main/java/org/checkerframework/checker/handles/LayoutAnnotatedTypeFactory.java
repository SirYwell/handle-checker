package org.checkerframework.checker.handles;

import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.IdentifierTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.tree.Tree;
import org.checkerframework.checker.handles.behavior.AppendArgumentLayoutsNode;
import org.checkerframework.checker.handles.behavior.BehaviorNode;
import org.checkerframework.checker.handles.behavior.ChangeReturnLayoutNode;
import org.checkerframework.checker.handles.behavior.ElementLayoutNode;
import org.checkerframework.checker.handles.behavior.FlattenNode;
import org.checkerframework.checker.handles.behavior.FunctionDescriptorOfNode;
import org.checkerframework.checker.handles.behavior.GroupElementByIndexNode;
import org.checkerframework.checker.handles.behavior.GroupElementByNameNode;
import org.checkerframework.checker.handles.behavior.InsertArgumentLayoutsNode;
import org.checkerframework.checker.handles.behavior.NormalNode;
import org.checkerframework.checker.handles.behavior.OptionalNode;
import org.checkerframework.checker.handles.behavior.PaddingLayoutNode;
import org.checkerframework.checker.handles.behavior.ReturnLayoutNode;
import org.checkerframework.checker.handles.behavior.SelectNode;
import org.checkerframework.checker.handles.behavior.SequenceElementByIndexNode;
import org.checkerframework.checker.handles.behavior.SequenceElementByRangeNode;
import org.checkerframework.checker.handles.behavior.SequenceLayoutNode;
import org.checkerframework.checker.handles.behavior.SpecialResultNode;
import org.checkerframework.checker.handles.behavior.StructLayoutNode;
import org.checkerframework.checker.handles.behavior.TargetLayoutNode;
import org.checkerframework.checker.handles.behavior.UnionLayoutNode;
import org.checkerframework.checker.handles.behavior.WithByteAlignmentNode;
import org.checkerframework.checker.handles.behavior.WithElementCountNode;
import org.checkerframework.checker.handles.behavior.WithNameNode;
import org.checkerframework.checker.handles.behavior.WithTargetLayoutNode;
import org.checkerframework.checker.handles.behavior.WithoutNameNode;
import org.checkerframework.checker.handles.behavior.WithoutTargetLayoutNode;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.Context;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.context.ParseContext;
import org.checkerframework.checker.handles.qual.BottomHandle;
import org.checkerframework.checker.handles.qual.BottomLayout;
import org.checkerframework.checker.handles.qual.Descriptor;
import org.checkerframework.checker.handles.qual.Layout;
import org.checkerframework.checker.handles.qual.PathElement;
import org.checkerframework.checker.handles.qual.UnknownLayout;
import org.checkerframework.checker.handles.type.DescriptorType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.LongType;
import org.checkerframework.checker.handles.type.PathElementType;
import org.checkerframework.checker.handles.type.StringType;
import org.checkerframework.checker.handles.type.Type;
import org.checkerframework.checker.handles.util.AnnotationSupport;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.common.basetype.BaseAnnotatedTypeFactory;
import org.checkerframework.common.basetype.BaseTypeChecker;
import org.checkerframework.common.value.ValueChecker;
import org.checkerframework.common.value.qual.IntVal;
import org.checkerframework.common.value.qual.StringVal;
import org.checkerframework.common.value.qual.UnknownVal;
import org.checkerframework.framework.type.AnnotatedTypeMirror;
import org.checkerframework.framework.type.ElementQualifierHierarchy;
import org.checkerframework.framework.type.QualifierHierarchy;
import org.checkerframework.framework.type.treeannotator.ListTreeAnnotator;
import org.checkerframework.framework.type.treeannotator.TreeAnnotator;
import org.checkerframework.javacutil.AnnotationUtils;
import org.checkerframework.javacutil.ElementUtils;
import org.checkerframework.javacutil.TreeUtils;

import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Elements;
import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.checkerframework.checker.handles.util.AnnotatorSupport.extractType;
import static org.checkerframework.javacutil.AnnotationUtils.getElementValueArray;

public class LayoutAnnotatedTypeFactory extends BaseAnnotatedTypeFactory {

    private static final BehaviorNode<LayoutType> UNKNOWN_LAYOUT = new SpecialResultNode<>(UnknownResult.LAYOUT);
    private static final BehaviorNode<DescriptorType> UNKNOWN_DESCRIPTOR = new SpecialResultNode<>(UnknownResult.DESCRIPTOR);
    private static final BehaviorNode<PathElementType> UNKNOWN_PATH_ELEMENT = new SpecialResultNode<>(UnknownResult.PATH_ELEMENT);
    private static final BehaviorNode<LongType> UNKNOWN_LONG = new SpecialResultNode<>(UnknownResult.LONG);
    private static final BehaviorNode<IntType> UNKNOWN_INT = new SpecialResultNode<>(UnknownResult.INT);
    private static final BehaviorNode<StringType> UNKNOWN_STRING = new SpecialResultNode<>(UnknownResult.STRING);

    private static final BehaviorNode<LayoutType> NO_LAYOUT = new SpecialResultNode<>(IllegalResult.LAYOUT);
    private static final BehaviorNode<DescriptorType> NO_DESCRIPTOR = new SpecialResultNode<>(IllegalResult.DESCRIPTOR);
    private static final BehaviorNode<PathElementType> NO_PATH_ELEMENT = new SpecialResultNode<>(IllegalResult.PATH_ELEMENT);
    private static final BehaviorNode<LongType> NO_LONG = new SpecialResultNode<>(IllegalResult.LONG);
    private static final BehaviorNode<IntType> NO_INT = new SpecialResultNode<>(IllegalResult.INT);
    private static final BehaviorNode<StringType> NO_STRING = new SpecialResultNode<>(IllegalResult.STRING);

    public final ExecutableElement layoutValueMethod =
        TreeUtils.getMethod(Layout.class, "value", 0, getProcessingEnv());
    public final ExecutableElement descriptorValueMethod =
        TreeUtils.getMethod(Descriptor.class, "value", 0, getProcessingEnv());
    public final ExecutableElement pathElementValueMethod =
        TreeUtils.getMethod(PathElement.class, "value", 0, getProcessingEnv());
    private final ExecutableElement stringValValueMethod =
        TreeUtils.getMethod(StringVal.class, "value", 0, getProcessingEnv());
    private final ExecutableElement intValValueMethod =
        TreeUtils.getMethod(IntVal.class, "value", 0, getProcessingEnv());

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
        return Set.of(UnknownLayout.class, Layout.class, Descriptor.class, PathElement.class, BottomLayout.class);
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
            final Stream<LayoutType> layouts = AnnotationSupport.extractLayout(annotation, context);
            final AnnotationMirror replacement = AnnotationSupport.toLayoutAnnotation(layouts, context);
            type.replaceAnnotation(replacement);
        }
        annotation = type.getAnnotation(Descriptor.class);
        if (annotation != null) {
            final Context context = new ParseContext(LayoutAnnotatedTypeFactory.this, tree);
            final Stream<DescriptorType> descriptors = AnnotationSupport.extractDescriptor(annotation, context);
            final AnnotationMirror replacement = AnnotationSupport.toDescriptorAnnotation(descriptors, context);
            type.replaceAnnotation(replacement);
        }
        annotation = type.getAnnotation(PathElement.class);
        if (annotation != null) {
            final Context context = new ParseContext(LayoutAnnotatedTypeFactory.this, tree);
            final Stream<PathElementType> pathElements = AnnotationSupport.extractPathElement(annotation, context);
            final AnnotationMirror replacement = AnnotationSupport.toPathElementAnnotation(pathElements, context);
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

        private LayoutAnnotatedTypeFactory factory() {
            return LayoutAnnotatedTypeFactory.this;
        }

        @Override
        public Void visitMethodInvocation(MethodInvocationTree node, AnnotatedTypeMirror annotatedTypeMirror) {
            String className = getSuperTypeContainingMethod(node).toString();
            BehaviorNode<?> b = handleInvocation(className, identifier(node), node);
            if (b != null) {
                b.apply(new EvaluationContext(LayoutAnnotatedTypeFactory.this, annotatedTypeMirror, node));
            }
            return super.visitMethodInvocation(node, annotatedTypeMirror);
        }

        private Element getSuperTypeContainingMethod(MethodInvocationTree node) {
            ExecutableElement direct = TreeUtils.elementFromUse(node);
            Set<? extends ExecutableElement> overriddenMethods = ElementUtils.getOverriddenMethods(direct, types);
            return overriddenMethods.stream()
                .map(ExecutableElement::getEnclosingElement)
                .reduce(direct.getEnclosingElement(), (a, b) -> types.isSubtype(a.asType(), b.asType()) ? b : a);
        }

        static @Nullable String identifier(final MethodInvocationTree node) {
            if (node.getMethodSelect() instanceof MemberSelectTree mst) {
                return mst.getIdentifier().toString();
            } else if (node.getMethodSelect() instanceof IdentifierTree it) {
                return it.getName().toString();
            }
            return null;
        }

        private ExpressionTree receiver(MethodInvocationTree invocation) {
            return ((MemberSelectTree) invocation.getMethodSelect()).getExpression();
        }

        private BehaviorNode<?> handleInvocation(String className, String identifier, MethodInvocationTree node) {
            return switch (className) {
                case "java.lang.foreign.AddressLayout" -> handleAddressLayout(identifier, node);
                case "java.lang.foreign.FunctionDescriptor" -> handleFunctionDescriptor(identifier, node);
                case "java.lang.foreign.MemoryLayout" -> handleMemoryLayout(identifier, node);
                case "java.lang.foreign.MemoryLayout.PathElement" -> handlePathElement(identifier, node);
                case "java.lang.foreign.SequenceLayout" -> handleSequenceLayout(identifier, node);
                default -> null;
            };
        }

        private BehaviorNode<?> handleSequenceLayout(String identifier, MethodInvocationTree node) {
            return switch (identifier) {
                case "elementLayout" -> new ElementLayoutNode(
                    extractLayout(receiver(node))
                );
                case "flatten" -> new FlattenNode(
                    extractLayout(receiver(node))
                );
                case "withElementCount" -> new WithElementCountNode(
                    extractLayout(receiver(node)),
                    extractLongArgument(node.getArguments().getFirst())
                );
                default -> null;
            };
        }

        private BehaviorNode<?> handleAddressLayout(String identifier, MethodInvocationTree node) {
            return switch (identifier) {
                case "targetLayout" -> new OptionalNode<>(
                    new TargetLayoutNode(extractLayout(receiver(node)))
                );
                case "withTargetLayout" -> new WithTargetLayoutNode(
                    extractLayout(receiver(node)),
                    extractLayout(node.getArguments().getFirst())
                );
                case "withoutTargetLayout" -> new WithoutTargetLayoutNode(
                    extractLayout(receiver(node))
                );
                default -> null;
            };
        }

        private BehaviorNode<?> handlePathElement(String identifier, MethodInvocationTree node) {
            return switch (identifier) {
                case "dereferenceElement" ->
                    new NormalNode<>(PathElementType.class, List.of(PathElementType.DereferenceElementType.INSTANCE));
                case "groupElement" -> {
                    boolean byIndex = TreeUtils.elementFromUse(node)
                        .getParameters()
                        .getFirst()
                        .asType()
                        .getKind() == TypeKind.LONG;
                    if (byIndex) {
                        yield new GroupElementByIndexNode(extractLongArgument(node.getArguments().getFirst()));
                    }
                    yield new GroupElementByNameNode(extractStringArgument(node.getArguments().getFirst()));
                }
                case "sequenceElement" -> switch (node.getArguments().size()) {
                    case 0 -> new NormalNode<>(
                        PathElementType.class,
                        List.of(PathElementType.OpenSequenceElementType.INSTANCE)
                    );
                    case 1 -> new SequenceElementByIndexNode(extractLongArgument(node.getArguments().getFirst()));
                    case 2 -> new SequenceElementByRangeNode(
                        extractLongArgument(node.getArguments().getFirst()),
                        extractLongArgument(node.getArguments().getLast())
                    );
                    default -> null;
                };
                default -> null;
            };
        }

        private BehaviorNode<?> handleFunctionDescriptor(String identifier, MethodInvocationTree node) {
            return switch (identifier) {
                case "appendArgumentLayouts" -> new AppendArgumentLayoutsNode(
                    extractDescriptor(receiver(node)),
                    mapLayouts(node.getArguments())
                );
                case "changeReturnLayout" -> new ChangeReturnLayoutNode(
                    extractDescriptor(receiver(node)),
                    extractLayout(node.getArguments().getFirst())
                );
                case "dropReturnLayout" -> new ChangeReturnLayoutNode(
                    extractDescriptor(receiver(node)),
                    null // indicate dropReturnLayout
                );
                case "insertArgumentLayouts" -> new InsertArgumentLayoutsNode(
                    extractDescriptor(receiver(node)),
                    extractIntArgument(node.getArguments().getFirst()),
                    mapLayouts(node.getArguments().stream().skip(1).toList())
                );
                case "of" -> new FunctionDescriptorOfNode(
                    extractLayout(node.getArguments().getFirst()),
                    mapLayouts(node.getArguments().stream().skip(1).toList())
                );
                case "ofVoid" -> new FunctionDescriptorOfNode(
                    null,
                    mapLayouts(node.getArguments())
                );
                case "returnLayout" -> new OptionalNode<>(
                    new ReturnLayoutNode(extractDescriptor(receiver(node)))
                );
                default -> null;
            };
        }

        private BehaviorNode<?> handleMemoryLayout(String identifier, MethodInvocationTree node) {
            return switch (identifier) {
                case "paddingLayout" -> new PaddingLayoutNode(extractLongArgument(node.getArguments().getFirst()));
                case "select" -> new SelectNode(
                    extractLayout(receiver(node)),
                    mapPathElements(node.getArguments())
                );
                case "sequenceLayout" -> new SequenceLayoutNode(
                    extractLongArgument(node.getArguments().getFirst()),
                    extractLayout(node.getArguments().getLast())
                );
                case "structLayout" -> new StructLayoutNode(
                    mapLayouts(node.getArguments())
                );
                case "unionLayout" -> new UnionLayoutNode(
                    mapLayouts(node.getArguments())
                );
                case "withByteAlignment" -> new WithByteAlignmentNode(
                    extractLayout(receiver(node)),
                    extractLongArgument(node.getArguments().getFirst())
                );
                case "withName" -> new WithNameNode(
                    extractLayout(receiver(node)),
                    extractStringArgument(node.getArguments().getFirst())
                );
                case "withoutName" -> new WithoutNameNode(extractLayout(receiver(node)));
                default -> null;
            };
        }

        private List<BehaviorNode<LayoutType>> mapLayouts(List<? extends ExpressionTree> arguments) {
            List<BehaviorNode<LayoutType>> nodes = new ArrayList<>();
            for (ExpressionTree argument : arguments) {
                nodes.add(extractLayout(argument));
            }
            return nodes;
        }

        private BehaviorNode<DescriptorType> extractDescriptor(ExpressionTree node) {
            return extractType(factory(), node, UnknownLayout.class, UNKNOWN_DESCRIPTOR, NO_DESCRIPTOR, DescriptorType.class);
        }

        private BehaviorNode<StringType> extractStringArgument(final ExpressionTree argument) {
            final var factory = factory().getTypeFactoryOfSubchecker(ValueChecker.class);
            final AnnotatedTypeMirror type = factory.getAnnotatedType(argument);
            final AnnotationMirror annotation = type.getAnnotation(StringVal.class);
            if (annotation == null) {
                if (type.hasAnnotation(UnknownVal.class)) {
                    return UNKNOWN_STRING;
                }
                return NO_STRING;
            }
            final List<String> stringValues =
                getElementValueArray(annotation, factory().stringValValueMethod, String.class);
            final List<StringType> list = new ArrayList<>();
            for (final String stringValue : stringValues) {
                list.add(new StringType(stringValue));
            }
            return new NormalNode<>(StringType.class, list);
        }

        private BehaviorNode<LongType> extractLongArgument(final ExpressionTree argument) {
            final var factory = factory().getTypeFactoryOfSubchecker(ValueChecker.class);
            final AnnotatedTypeMirror type = factory.getAnnotatedType(argument);
            final AnnotationMirror annotation = type.getAnnotation(IntVal.class);
            if (annotation == null) {
                if (type.hasAnnotation(UnknownVal.class)) {
                    return UNKNOWN_LONG;
                }
                return NO_LONG;
            }
            final List<Long> longValues =
                getElementValueArray(annotation, factory().intValValueMethod, Long.class);
            final List<LongType> list = new ArrayList<>();
            for (final long longValue : longValues) {
                list.add(new LongType(longValue));
            }
            return new NormalNode<>(LongType.class, list);
        }

        private BehaviorNode<IntType> extractIntArgument(final ExpressionTree argument) {
            final var factory = factory().getTypeFactoryOfSubchecker(ValueChecker.class);
            final AnnotatedTypeMirror type = factory.getAnnotatedType(argument);
            final AnnotationMirror annotation = type.getAnnotation(IntVal.class);
            if (annotation == null) {
                if (type.hasAnnotation(UnknownVal.class)) {
                    return UNKNOWN_INT;
                }
                return NO_INT;
            }
            final List<Long> longValues =
                getElementValueArray(annotation, factory().intValValueMethod, Long.class);
            final List<IntType> list = new ArrayList<>();
            for (long intValues : longValues) {
                list.add(new IntType((int) intValues));
            }
            return new NormalNode<>(IntType.class, list);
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
                || areSameByClass(subQualifier, BottomLayout.class)) {
                return true;
            }
            if (areSameByClass(subQualifier, UnknownLayout.class)
                || areSameByClass(superQualifier, BottomLayout.class)) {
                return false;
            }

            var context = new ParseContext(LayoutAnnotatedTypeFactory.this, getVisitorTreePath().getLeaf());
            List<? extends Type> sub = AnnotationSupport.extractType(subQualifier, context).toList();
            List<? extends Type> sup = AnnotationSupport.extractType(superQualifier, context).toList();

            outer:
            for (Type subT : sub) {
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
                var context = new ParseContext(LayoutAnnotatedTypeFactory.this, getVisitorTreePath().getLeaf());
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
                var context = new ParseContext(LayoutAnnotatedTypeFactory.this, getVisitorTreePath().getLeaf());
                return AnnotationSupport.intersection(qualifier1, qualifier2, BottomHandle.class, context);
            }
            return null;
        }
    }

    private BehaviorNode<PathElementType> extractPathElement(ExpressionTree node) {
        return extractType(this, node, UnknownLayout.class, UNKNOWN_PATH_ELEMENT, NO_PATH_ELEMENT, PathElementType.class);
    }

    public List<BehaviorNode<PathElementType>> mapPathElements(List<? extends ExpressionTree> arguments) {
        List<BehaviorNode<PathElementType>> nodes = new ArrayList<>();
        for (ExpressionTree argument : arguments) {
            nodes.add(extractPathElement(argument));
        }
        return nodes;
    }

    public BehaviorNode<LayoutType> extractLayout(ExpressionTree node) {
        return extractType(this, node, UnknownLayout.class, UNKNOWN_LAYOUT, NO_LAYOUT, LayoutType.class);
    }
}
