package org.checkerframework.checker.handles;

import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.IdentifierTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.tree.Tree;
import org.checkerframework.checker.handles.behavior.AppendArgumentLayoutsNode;
import org.checkerframework.checker.handles.behavior.BehaviorNode;
import org.checkerframework.checker.handles.behavior.ChangeReturnLayoutNode;
import org.checkerframework.checker.handles.behavior.DescriptorNode;
import org.checkerframework.checker.handles.behavior.DirectDescriptorNode;
import org.checkerframework.checker.handles.behavior.DirectLayoutNode;
import org.checkerframework.checker.handles.behavior.DirectPathElementNode;
import org.checkerframework.checker.handles.behavior.ElementLayoutNode;
import org.checkerframework.checker.handles.behavior.FlattenNode;
import org.checkerframework.checker.handles.behavior.FunctionDescriptorOfNode;
import org.checkerframework.checker.handles.behavior.GroupElementByIndexNode;
import org.checkerframework.checker.handles.behavior.GroupElementByNameNode;
import org.checkerframework.checker.handles.behavior.InsertArgumentLayoutsNode;
import org.checkerframework.checker.handles.behavior.IntNode;
import org.checkerframework.checker.handles.behavior.LayoutNode;
import org.checkerframework.checker.handles.behavior.LongNode;
import org.checkerframework.checker.handles.behavior.OptionalNode;
import org.checkerframework.checker.handles.behavior.PaddingLayoutNode;
import org.checkerframework.checker.handles.behavior.PathElementNode;
import org.checkerframework.checker.handles.behavior.ReturnLayoutNode;
import org.checkerframework.checker.handles.behavior.SelectNode;
import org.checkerframework.checker.handles.behavior.SequenceElementByIndexNode;
import org.checkerframework.checker.handles.behavior.SequenceElementByRangeNode;
import org.checkerframework.checker.handles.behavior.SequenceLayoutNode;
import org.checkerframework.checker.handles.behavior.StringNode;
import org.checkerframework.checker.handles.behavior.StructLayoutNode;
import org.checkerframework.checker.handles.behavior.TargetLayout;
import org.checkerframework.checker.handles.behavior.UnionLayoutNode;
import org.checkerframework.checker.handles.behavior.WithByteAlignmentNode;
import org.checkerframework.checker.handles.behavior.WithElementCountNode;
import org.checkerframework.checker.handles.behavior.WithNameNode;
import org.checkerframework.checker.handles.behavior.WithTargetLayoutNode;
import org.checkerframework.checker.handles.behavior.WithoutNameNode;
import org.checkerframework.checker.handles.behavior.WithoutTargetLayoutNode;
import org.checkerframework.checker.handles.context.Context;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.context.ParseContext;
import org.checkerframework.checker.handles.parser.DescriptorParser;
import org.checkerframework.checker.handles.parser.LayoutParser;
import org.checkerframework.checker.handles.parser.PathElementParser;
import org.checkerframework.checker.handles.qual.Descriptor;
import org.checkerframework.checker.handles.qual.Layout;
import org.checkerframework.checker.handles.qual.LayoutBottom;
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
import org.checkerframework.checker.nullness.qual.PolyNull;
import org.checkerframework.common.basetype.BaseAnnotatedTypeFactory;
import org.checkerframework.common.basetype.BaseTypeChecker;
import org.checkerframework.common.value.ValueChecker;
import org.checkerframework.common.value.qual.IntVal;
import org.checkerframework.common.value.qual.StringVal;
import org.checkerframework.framework.type.AnnotatedTypeMirror;
import org.checkerframework.framework.type.ElementQualifierHierarchy;
import org.checkerframework.framework.type.QualifierHierarchy;
import org.checkerframework.framework.type.treeannotator.ListTreeAnnotator;
import org.checkerframework.framework.type.treeannotator.TreeAnnotator;
import org.checkerframework.javacutil.AnnotationBuilder;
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

import static org.checkerframework.javacutil.AnnotationUtils.getElementValueArray;

public class LayoutAnnotatedTypeFactory extends BaseAnnotatedTypeFactory {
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
        return Set.of(UnknownLayout.class, Layout.class, Descriptor.class, PathElement.class, LayoutBottom.class);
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

        private static final DirectLayoutNode DEFAULT_LAYOUT = new DirectLayoutNode(List.of());
        private static final DirectDescriptorNode DEFAULT_DESCRIPTOR = new DirectDescriptorNode(List.of());
        private static final DirectPathElementNode DEFAULT_PATH_ELEMENT = new DirectPathElementNode(List.of());
        private static final LongNode DEFAULT_LONG = new LongNode(List.of());
        private static final IntNode DEFAULT_INT = new IntNode(List.of());
        private static final StringNode DEFAULT_STRING = new StringNode(List.of());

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
                    extractLayout(receiver(node), DEFAULT_LAYOUT)
                );
                case "flatten" -> new FlattenNode(
                    extractLayout(receiver(node), DEFAULT_LAYOUT)
                );
                case "withElementCount" -> new WithElementCountNode(
                    extractLayout(receiver(node), DEFAULT_LAYOUT),
                    extractLongArgument(node.getArguments().getFirst())
                );
                default -> null;
            };
        }

        private BehaviorNode<?> handleAddressLayout(String identifier, MethodInvocationTree node) {
            return switch (identifier) {
                case "targetLayout" -> new OptionalNode<>(
                    new TargetLayout(extractLayout(receiver(node), DEFAULT_LAYOUT))
                );
                case "withTargetLayout" -> new WithTargetLayoutNode(
                    extractLayout(receiver(node), DEFAULT_LAYOUT),
                    extractLayout(node.getArguments().getFirst(), DEFAULT_LAYOUT)
                );
                case "withoutTargetLayout" -> new WithoutTargetLayoutNode(
                    extractLayout(receiver(node), DEFAULT_LAYOUT)
                );
                default -> null;
            };
        }

        private BehaviorNode<?> handlePathElement(String identifier, MethodInvocationTree node) {
            return switch (identifier) {
                case "dereferenceElement" ->
                    new DirectPathElementNode(List.of(PathElementType.DereferenceElementType.INSTANCE));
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
                    case 0 -> new DirectPathElementNode(List.of(PathElementType.OpenSequenceElementType.INSTANCE));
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
                    extractDescriptor(receiver(node), DEFAULT_DESCRIPTOR),
                    mapLayouts(node.getArguments())
                );
                case "changeReturnLayout" -> new ChangeReturnLayoutNode(
                    extractDescriptor(receiver(node), DEFAULT_DESCRIPTOR),
                    extractLayout(node.getArguments().getFirst(), DEFAULT_LAYOUT)
                );
                case "dropReturnLayout" -> new ChangeReturnLayoutNode(
                    extractDescriptor(receiver(node), DEFAULT_DESCRIPTOR),
                    null // indicate dropReturnLayout
                );
                case "insertArgumentLayouts" -> new InsertArgumentLayoutsNode(
                    extractDescriptor(receiver(node), DEFAULT_DESCRIPTOR),
                    extractIntArgument(node.getArguments().getFirst()),
                    mapLayouts(node.getArguments().stream().skip(1).toList())
                );
                case "of" -> new FunctionDescriptorOfNode(
                    extractLayout(node.getArguments().getFirst(), DEFAULT_LAYOUT),
                    mapLayouts(node.getArguments().stream().skip(1).toList())
                );
                case "ofVoid" -> new FunctionDescriptorOfNode(
                    null,
                    mapLayouts(node.getArguments())
                );
                case "returnLayout" -> new OptionalNode<>(
                    new ReturnLayoutNode(extractDescriptor(receiver(node), DEFAULT_DESCRIPTOR))
                );
                default -> null;
            };
        }

        private BehaviorNode<?> handleMemoryLayout(String identifier, MethodInvocationTree node) {
            return switch (identifier) {
                case "paddingLayout" -> new PaddingLayoutNode(extractLongArgument(node.getArguments().getFirst()));
                case "select" -> new SelectNode(
                    extractLayout(receiver(node), DEFAULT_LAYOUT),
                    mapPathElements(node.getArguments())
                );
                case "sequenceLayout" -> new SequenceLayoutNode(
                    extractLongArgument(node.getArguments().getFirst()),
                    extractLayout(node.getArguments().getLast(), DEFAULT_LAYOUT)
                );
                case "structLayout" -> new StructLayoutNode(
                    mapLayouts(node.getArguments())
                );
                case "unionLayout" -> new UnionLayoutNode(
                    mapLayouts(node.getArguments())
                );
                case "withByteAlignment" -> new WithByteAlignmentNode(
                    extractLayout(receiver(node), DEFAULT_LAYOUT),
                    extractLongArgument(node.getArguments().getFirst())
                );
                case "withName" -> new WithNameNode(
                    extractLayout(receiver(node), DEFAULT_LAYOUT),
                    extractStringArgument(node.getArguments().getFirst())
                );
                case "withoutName" -> new WithoutNameNode(extractLayout(receiver(node), DEFAULT_LAYOUT));
                default -> null;
            };
        }

        private List<LayoutNode> mapLayouts(List<? extends ExpressionTree> arguments) {
            List<LayoutNode> nodes = new ArrayList<>();
            for (ExpressionTree argument : arguments) {
                nodes.add(extractLayout(argument, DEFAULT_LAYOUT));
            }
            return nodes;
        }

        private @PolyNull DescriptorNode extractDescriptor(final ExpressionTree node,
                                                           @PolyNull DescriptorNode defaultValue) {
            final AnnotatedTypeMirror type = getAnnotatedType(node);
            final AnnotationMirror annotation = type.getAnnotation(Descriptor.class);
            if (annotation == null) {
                return defaultValue;
            }
            final List<DescriptorType> normalized = AnnotationSupport.extractDescriptor(
                annotation,
                new ParseContext(LayoutAnnotatedTypeFactory.this, node)
            ).toList();
            return new DirectDescriptorNode(normalized);
        }

        private StringNode extractStringArgument(final ExpressionTree argument) {
            final AnnotationMirror annotation = valueAnnotation(argument, StringVal.class);
            if (annotation == null) {
                return DEFAULT_STRING;
            }
            final List<String> stringValues =
                getElementValueArray(annotation, factory().stringValValueMethod, String.class);
            final List<StringType> list = new ArrayList<>();
            for (final String stringValue : stringValues) {
                list.add(new StringType(stringValue));
            }
            return new StringNode(list);
        }

        private LongNode extractLongArgument(final ExpressionTree argument) {
            final AnnotationMirror annotation = valueAnnotation(argument, IntVal.class);
            if (annotation == null) {
                return DEFAULT_LONG;
            }
            final List<Long> longValues =
                getElementValueArray(annotation, factory().intValValueMethod, Long.class);
            final List<LongType> list = new ArrayList<>();
            for (final long longValue : longValues) {
                list.add(new LongType(longValue));
            }
            return new LongNode(list);
        }

        private IntNode extractIntArgument(final ExpressionTree argument) {
            final AnnotationMirror annotation = valueAnnotation(argument, IntVal.class);
            if (annotation == null) {
                return DEFAULT_INT;
            }
            final List<Long> longValues =
                getElementValueArray(annotation, factory().intValValueMethod, Long.class);
            final List<IntType> list = new ArrayList<>();
            for (long intValues : longValues) {
                list.add(new IntType((int) intValues));
            }
            return new IntNode(list);
        }

        private AnnotationMirror valueAnnotation(ExpressionTree argument, Class<? extends Annotation> annoClass) {
            final var factory = factory().getTypeFactoryOfSubchecker(ValueChecker.class);
            final AnnotatedTypeMirror type = factory.getAnnotatedType(argument);
            return type.getAnnotation(annoClass);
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
                    case "org.checkerframework.checker.handles.qual.Descriptor" -> {
                        final List<String> s1 = getElementValueArray(qualifier1, descriptorValueMethod, String.class);
                        final List<String> s2 = getElementValueArray(qualifier2, descriptorValueMethod, String.class);
                        final var context =
                            new EvaluationContext(LayoutAnnotatedTypeFactory.this, null,
                                getVisitorTreePath().getLeaf());
                        final List<String> combined = Stream.concat(s1.stream(), s2.stream())
                            .map(s -> DescriptorParser.INSTANCE.parse(s, context))
                            .map(DescriptorType::toString)
                            .distinct()
                            .toList();
                        yield new AnnotationBuilder(getProcessingEnv(), Descriptor.class)
                            .setValue(descriptorValueMethod, combined)
                            .build();
                    }
                    case "org.checkerframework.checker.handles.qual.PathElement" -> {
                        final List<String> s1 = getElementValueArray(qualifier1, pathElementValueMethod, String.class);
                        final List<String> s2 = getElementValueArray(qualifier2, pathElementValueMethod, String.class);
                        final var context =
                            new EvaluationContext(LayoutAnnotatedTypeFactory.this, null,
                                getVisitorTreePath().getLeaf());
                        final List<String> combined = Stream.concat(s1.stream(), s2.stream())
                            .map(s -> PathElementParser.INSTANCE.parse(s, context))
                            .map(PathElementType::toString)
                            .distinct()
                            .toList();
                        yield new AnnotationBuilder(getProcessingEnv(), PathElement.class)
                            .setValue(pathElementValueMethod, combined)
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

    private @PolyNull PathElementNode extractPathElement(final ExpressionTree node,
                                                         @PolyNull PathElementNode defaultValue) {
        final AnnotatedTypeMirror type = getAnnotatedType(node);
        final AnnotationMirror annotation = type.getAnnotation(PathElement.class);
        if (annotation == null) {
            return defaultValue;
        }
        final List<PathElementType> normalized = AnnotationSupport.extractPathElement(
            annotation,
            new ParseContext(LayoutAnnotatedTypeFactory.this, node)
        ).toList();
        return new DirectPathElementNode(normalized);
    }

    public List<PathElementNode> mapPathElements(List<? extends ExpressionTree> arguments) {
        List<PathElementNode> nodes = new ArrayList<>();
        for (ExpressionTree argument : arguments) {
            nodes.add(extractPathElement(argument, LayoutTreeAnnotator.DEFAULT_PATH_ELEMENT));
        }
        return nodes;
    }

    public @PolyNull LayoutNode extractLayout(final ExpressionTree node,
                                               @PolyNull LayoutNode defaultValue) {
        final AnnotatedTypeMirror type = getAnnotatedType(node);
        final AnnotationMirror annotation = type.getAnnotation(Layout.class);
        if (annotation == null) {
            return defaultValue;
        }
        final List<LayoutType> normalized = AnnotationSupport.extractLayout(
            annotation,
            new ParseContext(LayoutAnnotatedTypeFactory.this, node)
        ).toList();
        return new DirectLayoutNode(normalized);
    }
}
