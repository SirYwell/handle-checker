package org.checkerframework.checker.handles;

import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Elements;

import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.tree.PrimitiveTypeTree;
import com.sun.source.tree.Tree;
import org.checkerframework.checker.handles.behavior.AppendParameterTypesNode;
import org.checkerframework.checker.handles.behavior.ArrayConstructorNode;
import org.checkerframework.checker.handles.behavior.ArrayElementGetterNode;
import org.checkerframework.checker.handles.behavior.ArrayElementSetterNode;
import org.checkerframework.checker.handles.behavior.ArrayLengthNode;
import org.checkerframework.checker.handles.behavior.AsTypeNode;
import org.checkerframework.checker.handles.behavior.BehaviorNode;
import org.checkerframework.checker.handles.behavior.BindToNode;
import org.checkerframework.checker.handles.behavior.BooleanNode;
import org.checkerframework.checker.handles.behavior.CatchExceptionNode;
import org.checkerframework.checker.handles.behavior.ChangeParameterTypeNode;
import org.checkerframework.checker.handles.behavior.ChangeReturnTypeNode;
import org.checkerframework.checker.handles.behavior.ClassNode;
import org.checkerframework.checker.handles.behavior.CollectArgumentsNode;
import org.checkerframework.checker.handles.behavior.ConstantNode;
import org.checkerframework.checker.handles.behavior.CountedLoopNode;
import org.checkerframework.checker.handles.behavior.DirectSignatureNode;
import org.checkerframework.checker.handles.behavior.DoWhileLoopNode;
import org.checkerframework.checker.handles.behavior.DropArgumentsNode;
import org.checkerframework.checker.handles.behavior.DropParameterTypesNode;
import org.checkerframework.checker.handles.behavior.DropReturnNode;
import org.checkerframework.checker.handles.behavior.EmptyNode;
import org.checkerframework.checker.handles.behavior.EraseNode;
import org.checkerframework.checker.handles.behavior.EvaluationContext;
import org.checkerframework.checker.handles.behavior.FilterArgumentsNode;
import org.checkerframework.checker.handles.behavior.FilterReturnValueNode;
import org.checkerframework.checker.handles.behavior.FoldArgumentsNode;
import org.checkerframework.checker.handles.behavior.GenericMethodTypeNode;
import org.checkerframework.checker.handles.behavior.GenericNode;
import org.checkerframework.checker.handles.behavior.GuardWithTestNode;
import org.checkerframework.checker.handles.behavior.IdentityNode;
import org.checkerframework.checker.handles.behavior.InsertArgumentsNode;
import org.checkerframework.checker.handles.behavior.InsertParameterTypesNode;
import org.checkerframework.checker.handles.behavior.IntNode;
import org.checkerframework.checker.handles.behavior.InvokeExactNode;
import org.checkerframework.checker.handles.behavior.InvokeNode;
import org.checkerframework.checker.handles.behavior.MethodTypeNode;
import org.checkerframework.checker.handles.behavior.SignatureNode;
import org.checkerframework.checker.handles.behavior.TableSwitchNode;
import org.checkerframework.checker.handles.behavior.ThrowExceptionNode;
import org.checkerframework.checker.handles.behavior.TryFinallyNode;
import org.checkerframework.checker.handles.behavior.TypeNode;
import org.checkerframework.checker.handles.behavior.UnwrapNode;
import org.checkerframework.checker.handles.behavior.WhileLoopNode;
import org.checkerframework.checker.handles.behavior.WrapNode;
import org.checkerframework.checker.handles.behavior.ZeroNode;
import org.checkerframework.checker.handles.parser.SignatureParser;
import org.checkerframework.checker.handles.parser.TypeParser;
import org.checkerframework.checker.handles.qual.AccessorBottom;
import org.checkerframework.checker.handles.qual.HandleMethod;
import org.checkerframework.checker.handles.qual.Signature;
import org.checkerframework.checker.handles.qual.SignatureBottom;
import org.checkerframework.checker.handles.qual.UnknownAccessor;
import org.checkerframework.checker.handles.qual.UnknownSignature;
import org.checkerframework.checker.handles.type.BooleanType;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.checker.nullness.qual.PolyNull;
import org.checkerframework.common.basetype.BaseAnnotatedTypeFactory;
import org.checkerframework.common.basetype.BaseTypeChecker;
import org.checkerframework.common.reflection.ClassValChecker;
import org.checkerframework.common.reflection.qual.ClassVal;
import org.checkerframework.common.value.ValueChecker;
import org.checkerframework.common.value.qual.BoolVal;
import org.checkerframework.common.value.qual.IntVal;
import org.checkerframework.framework.type.AnnotatedTypeMirror;
import org.checkerframework.framework.type.ElementQualifierHierarchy;
import org.checkerframework.framework.type.QualifierHierarchy;
import org.checkerframework.framework.type.treeannotator.ListTreeAnnotator;
import org.checkerframework.framework.type.treeannotator.TreeAnnotator;
import org.checkerframework.framework.type.typeannotator.ListTypeAnnotator;
import org.checkerframework.framework.type.typeannotator.TypeAnnotator;
import org.checkerframework.javacutil.AnnotationBuilder;
import org.checkerframework.javacutil.AnnotationUtils;
import org.checkerframework.javacutil.TreeUtils;
import org.checkerframework.javacutil.TypesUtils;

import static org.checkerframework.javacutil.AnnotationUtils.getElementValueArray;

@SuppressWarnings("this-escape")
public class MethodHandleAnnotatedTypeFactory extends BaseAnnotatedTypeFactory {
    private static final ScopedValue<Tree> TREE_CONTEXT = ScopedValue.newInstance();
    private final ExecutableElement receiverMethod =
        TreeUtils.getMethod(HandleMethod.class, "receiver", 0, getProcessingEnv());
    private final ExecutableElement classValValueMethod =
        TreeUtils.getMethod(ClassVal.class, "value", 0, getProcessingEnv());
    private final ExecutableElement signatureValueMethod =
        TreeUtils.getMethod(Signature.class, "value", 0, getProcessingEnv());
    private final ExecutableElement intValValueMethod =
        TreeUtils.getMethod(IntVal.class, "value", 0, getProcessingEnv());
    private final ExecutableElement boolValValueMethod =
        TreeUtils.getMethod(BoolVal.class, "value", 0, getProcessingEnv());

    public MethodHandleAnnotatedTypeFactory(final BaseTypeChecker checker, final boolean useFlow) {
        super(checker, useFlow);
        postInit();
    }

    public MethodHandleAnnotatedTypeFactory(final BaseTypeChecker checker) {
        super(checker);
        postInit();
    }

    @Override
    protected Set<Class<? extends Annotation>> createSupportedTypeQualifiers() {
        return Set.of(UnknownSignature.class, Signature.class, SignatureBottom.class);
    }

    @Override
    protected void addComputedTypeAnnotations(final Tree tree, final AnnotatedTypeMirror type) {
        final AnnotationMirror annotation = type.getAnnotation(Signature.class);
        if (annotation != null) {
            final List<String> signatures = getElementValueArray(annotation, signatureValueMethod, String.class);
            final EvaluationContext context = new EvaluationContext(this, type, tree);
            final List<String> list = signatures.stream()
                .map(s -> SignatureParser.INSTANCE.parse(s, context))
                .map(SignatureType::toString)
                .toList();
            final AnnotationMirror replacement = new AnnotationBuilder(getProcessingEnv(), Signature.class)
                .setValue("value", list)
                .build();
            type.replaceAnnotation(replacement);
        }
        ScopedValue.where(TREE_CONTEXT, tree)
            .run(() -> super.addComputedTypeAnnotations(tree, type));
    }

    @Override
    protected TreeAnnotator createTreeAnnotator() {
        return new ListTreeAnnotator(new HandlesTreeAnnotator(), super.createTreeAnnotator());
    }

    @Override
    protected TypeAnnotator createTypeAnnotator() {
        return new ListTypeAnnotator(new HandlesTypeAnnotator(), super.createTypeAnnotator());
    }

    @Override
    protected QualifierHierarchy createQualifierHierarchy() {
        return new SignatureQualifierHierarchy(this.getSupportedTypeQualifiers(), this.getElementUtils());
    }

    private class HandlesTreeAnnotator extends TreeAnnotator {

        private static final DirectSignatureNode DEFAULT_SIGNATURE = new DirectSignatureNode(List.of());

        protected HandlesTreeAnnotator() {
            super(MethodHandleAnnotatedTypeFactory.this);
        }

        @Override
        public Void visitMethodInvocation(final MethodInvocationTree node,
                                          final AnnotatedTypeMirror annotatedTypeMirror) {
            final BehaviorNode<?> b =
                handleMethodCall(TreeUtils.elementFromUse(node).getEnclosingElement().toString(), node);
            if (b == null) {
                return null;
            }
            b.apply(new EvaluationContext(MethodHandleAnnotatedTypeFactory.this, annotatedTypeMirror, node));
            return super.visitMethodInvocation(node, annotatedTypeMirror);
        }

        private BehaviorNode<?> handleMethodCall(final String receiver, final MethodInvocationTree node) {
            if (!(node.getMethodSelect() instanceof MemberSelectTree mst)) {
                return null;
            }
            final String identifier = mst.getIdentifier().toString();
            return switch (receiver) {
                case "java.lang.invoke.MethodHandles" -> handleMethodHandlesMethod(identifier, node);
                case "java.lang.invoke.MethodHandle" -> handleMethodHandleMethod(identifier, node);
                case "java.lang.invoke.MethodType" -> handleMethodTypeMethod(identifier, node);
                default -> null;
            };
        }

        private BehaviorNode<?> handleMethodTypeMethod(final String identifier, final MethodInvocationTree node) {
            return switch (identifier) {
                case "methodType" -> {
                    final List<ClassNode> arguments = mapArguments(node);
                    if (arguments.contains(null)) {
                        yield null;
                    }
                    yield new MethodTypeNode(arguments);
                }
                case "appendParameterTypes" ->
                    new AppendParameterTypesNode(extractSignature(receiver(node)), mapArguments(node));
                case "changeParameterType" -> new ChangeParameterTypeNode(
                    extractSignature(receiver(node)),
                    extractIntArgument(node.getArguments().getFirst()),
                    extractClassArgument(node, node.getArguments().getLast())
                );
                case "changeReturnType" -> new ChangeReturnTypeNode(extractSignature(receiver(node)),
                    extractClassArgument(node, node.getArguments().getFirst()));
                case "dropParameterTypes" -> new DropParameterTypesNode(
                    extractSignature(receiver(node)),
                    extractIntArgument(node.getArguments().getFirst()),
                    extractIntArgument(node.getArguments().getLast())
                );
                case "erase" -> new EraseNode(extractSignature(receiver(node)));
                case "generic" -> new GenericNode(extractSignature(receiver(node)));
                case "genericMethodType" -> {
                    BooleanNode finalArray;
                    if (node.getArguments().size() == 1) {
                        finalArray = new BooleanNode(List.of(BooleanType.FALSE));
                    } else {
                        finalArray = extractBooleanArgument(node.getArguments().getLast());
                    }
                    yield new GenericMethodTypeNode(extractIntArgument(node.getArguments().getFirst()), finalArray);
                }
                case "insertParameterTypes" -> new InsertParameterTypesNode(
                    extractSignature(receiver(node)),
                    extractIntArgument(node.getArguments().getFirst()),
                    mapArguments(node, node.getArguments().stream().skip(1))
                );
                case "unwrap" -> new UnwrapNode(extractSignature(receiver(node)));
                case "wrap" -> new WrapNode(extractSignature(receiver(node)));
                default -> null;
            };
        }

        private BooleanNode extractBooleanArgument(final ExpressionTree argument) {
            final var factory = getTypeFactoryOfSubchecker(ValueChecker.class);
            final AnnotatedTypeMirror type = factory.getAnnotatedType(argument);
            final AnnotationMirror annotation = type.getAnnotation(BoolVal.class);
            if (annotation == null) {
                return null;
            }
            final List<Boolean> boolValues = getElementValueArray(annotation, boolValValueMethod, Boolean.class);
            final List<BooleanType> list = new ArrayList<>();
            for (final Boolean boolValue : boolValues) {
                list.add(boolValue ? BooleanType.TRUE : BooleanType.FALSE);
            }
            return new BooleanNode(list);
        }

        private IntNode extractIntArgument(final ExpressionTree argument) {
            final var factory = getTypeFactoryOfSubchecker(ValueChecker.class);
            final AnnotatedTypeMirror type = factory.getAnnotatedType(argument);
            final AnnotationMirror annotation = type.getAnnotation(IntVal.class);
            if (annotation == null) {
                return null;
            }
            final List<Long> intValues = getElementValueArray(annotation, intValValueMethod, Long.class);
            final List<IntType> list = new ArrayList<>();
            for (final Long intValue : intValues) {
                if (intValue < Integer.MIN_VALUE || intValue > Integer.MAX_VALUE) {
                    return null;
                }
                list.add(new IntType(intValue.intValue()));
            }
            return new IntNode(list);
        }

        private BehaviorNode<?> handleMethodHandleMethod(final String identifier, final MethodInvocationTree node) {
            return switch (identifier) {
                case "asType" ->
                    new AsTypeNode(extractSignature(receiver(node)), extractSignature(node.getArguments().getFirst()));
                case "bindTo" ->
                    new BindToNode(extractSignature(receiver(node)), extractStaticType(node.getArguments(), 0));
                case "invoke" -> new InvokeNode(
                    extractSignature(receiver(node)),
                    staticArgumentTypes(node),
                    staticReturnType(node)
                );
                case "invokeExact" -> new InvokeExactNode(
                    extractSignature(receiver(node)),
                    staticArgumentTypes(node),
                    staticReturnType(node));
                case "type" -> new TypeNode(extractSignature(receiver(node)));
                default -> null;
            };
        }

        private ClassType staticReturnType(final MethodInvocationTree node) {
            return new ClassType(TreeUtils.typeOf(node));
        }

        private BehaviorNode<?> handleMethodHandlesMethod(final String identifier, final MethodInvocationTree node) {
            return switch (identifier) {
                case "arrayConstructor" ->
                    new ArrayConstructorNode(extractClassArgument(node, node.getArguments().getFirst()));
                case "arrayElementGetter" ->
                    new ArrayElementGetterNode(extractClassArgument(node, node.getArguments().getFirst()));
                case "arrayElementSetter" ->
                    new ArrayElementSetterNode(extractClassArgument(node, node.getArguments().getFirst()));
                case "arrayLength" -> new ArrayLengthNode(extractClassArgument(node, node.getArguments().getFirst()));
                case "catchException" -> new CatchExceptionNode(
                    extractSignature(node.getArguments().getFirst()),
                    extractClassArgument(node, node.getArguments().get(1)),
                    extractSignature(node.getArguments().getLast())
                );
                case "collectArguments" -> new CollectArgumentsNode(
                    extractSignature(node.getArguments().getFirst()),
                    extractIntArgument(node.getArguments().get(1)),
                    extractSignature(node.getArguments().getLast())
                );
                case "constant" -> new ConstantNode(
                    extractClassArgument(node, node.getArguments().getFirst()),
                    extractStaticType(node.getArguments(), 1)
                );
                case "countedLoop" -> {
                    final SignatureNode s0 = extractSignature(node.getArguments().get(0));
                    final SignatureNode s1 = extractSignature(node.getArguments().get(1));
                    final SignatureNode s2 = extractSignature(node.getArguments().get(2));
                    if (node.getArguments().size() == 3) {
                        yield new CountedLoopNode(new EmptyNode(new TypeNode(s0)), s0, s1, s2);
                    }
                    assert node.getArguments().size() == 4;
                    yield new CountedLoopNode(s0, s1, s2, extractSignature(node.getArguments().getLast()));
                }
                case "doWhileLoop" -> new DoWhileLoopNode(
                    extractSignature(node.getArguments().get(0)),
                    extractSignature(node.getArguments().get(1)),
                    extractSignature(node.getArguments().get(2))
                );
                case "dropArguments" -> {
                    if (node.getArguments().size() == 3 &&
                        !TypesUtils.isClass(TreeUtils.typeOf(node.getArguments().getLast()))) {
                        yield null;
                    }
                    yield new DropArgumentsNode(
                        extractSignature(node.getArguments().get(0)),
                        extractIntArgument(node.getArguments().get(1)),
                        mapArguments(node, node.getArguments().stream().skip(2))
                    );
                }
                case "dropReturn" -> new DropReturnNode(extractSignature(node.getArguments().getFirst()));
                case "empty" -> new EmptyNode(extractSignature(node.getArguments().getFirst()));
                case "filterArguments" -> new FilterArgumentsNode(
                    extractSignature(node.getArguments().get(0)),
                    extractIntArgument(node.getArguments().get(1)),
                    mapToSignatures(node.getArguments().stream().skip(2))
                );
                case "filterReturnValue" -> new FilterReturnValueNode(
                    extractSignature(node.getArguments().getFirst()),
                    extractSignature(node.getArguments().getLast())
                );
                case "foldArguments" -> {
                    IntNode pos;
                    if (node.getArguments().size() == 2) {
                        pos = new IntNode(List.of(new IntType(0)));
                    } else {
                        assert node.getArguments().size() == 3;
                        pos = extractIntArgument(node.getArguments().get(1));
                    }
                    yield new FoldArgumentsNode(
                        extractSignature(node.getArguments().getFirst()),
                        pos,
                        extractSignature(node.getArguments().getLast())
                    );
                }
                case "guardWithTest" -> new GuardWithTestNode(
                    extractSignature(node.getArguments().get(0)),
                    extractSignature(node.getArguments().get(1)),
                    extractSignature(node.getArguments().get(2))
                );
                case "identity" -> new IdentityNode(extractClassArgument(node, node.getArguments().getFirst()));
                case "insertArguments" -> new InsertArgumentsNode(
                    extractSignature(node.getArguments().get(0)),
                    extractIntArgument(node.getArguments().get(1)),
                    staticArgumentTypes(node.getArguments().stream().skip(2))
                );
                case "tableSwitch" -> new TableSwitchNode(
                    extractSignature(node.getArguments().getFirst()),
                    mapToSignatures(node.getArguments().stream().skip(1))
                );
                case "throwException" -> new ThrowExceptionNode(
                    extractClassArgument(node, node.getArguments().getFirst()),
                    extractClassArgument(node, node.getArguments().getLast())
                );
                case "tryFinally" -> new TryFinallyNode(
                    extractSignature(node.getArguments().getFirst()),
                    extractSignature(node.getArguments().getLast())
                );
                case "whileLoop" -> new WhileLoopNode(
                    extractSignature(node.getArguments().get(0)),
                    extractSignature(node.getArguments().get(1)),
                    extractSignature(node.getArguments().get(2))
                );
                case "zero" -> new ZeroNode(extractClassArgument(node, node.getArguments().getFirst()));
                default -> null;
            };
        }

        private ClassType extractStaticType(final List<? extends ExpressionTree> arguments, int index) {
            final ExpressionTree expressionTree = arguments.get(index);
            final AnnotatedTypeMirror type = getAnnotatedType(expressionTree);
            return new ClassType(type.getUnderlyingType());
        }

        private @PolyNull SignatureNode extractSignature(final ExpressionTree node,
                                                         @PolyNull SignatureNode defaultValue) {
            final AnnotatedTypeMirror type = getAnnotatedType(node);
            final AnnotationMirror annotation = type.getAnnotation(Signature.class);
            if (annotation == null) {
                return defaultValue;
            }
            final EvaluationContext context = new EvaluationContext(MethodHandleAnnotatedTypeFactory.this, type, node);
            final List<String> raw = getElementValueArray(annotation, signatureValueMethod, String.class);
            final List<SignatureType> normalized = raw.stream()
                .map(value -> SignatureParser.INSTANCE.parse(value, context))
                .toList();
            return new DirectSignatureNode(normalized);
        }

        private SignatureNode extractSignature(final ExpressionTree node) {
            return extractSignature(node, DEFAULT_SIGNATURE);
        }

        private ClassNode extractClassArgument(final MethodInvocationTree node,
                                               final ExpressionTree expressionTree) {
            final var classValATF = getTypeFactoryOfSubchecker(ClassValChecker.class);
            final AnnotatedTypeMirror type = classValATF.getAnnotatedType(expressionTree);
            final AnnotationMirror annotation = type.getAnnotation(ClassVal.class);
            if (annotation == null) {
                // TODO properly deal with void types
                if (expressionTree instanceof MemberSelectTree mst
                    && mst.getExpression() instanceof PrimitiveTypeTree ptt
                    && ptt.getPrimitiveTypeKind() == TypeKind.VOID
                ) {
                    return new ClassNode(
                        List.of(new ClassType(getProcessingEnv().getTypeUtils().getNoType(TypeKind.VOID))));
                }
                return null;
            }
            final EvaluationContext context = new EvaluationContext(MethodHandleAnnotatedTypeFactory.this, type, node);
            final List<ClassType> classTypes =
                getElementValueArray(annotation, classValValueMethod, String.class)
                    .stream()
                    .map(r -> TypeParser.INSTANCE.parse(r, context))
                    .toList();
            return new ClassNode(classTypes);
        }

        private List<ClassType> staticArgumentTypes(final MethodInvocationTree node) {
            return staticArgumentTypes(node.getArguments().stream());
        }

        private List<ClassType> staticArgumentTypes(final Stream<? extends ExpressionTree> stream) {
            return stream
                .map(TreeUtils::typeOf)
                .map(ClassType::new)
                .toList();
        }

        private List<ClassNode> mapArguments(final MethodInvocationTree node) {
            final Stream<? extends ExpressionTree> stream = node.getArguments().stream();
            return mapArguments(node, stream);
        }

        private List<ClassNode> mapArguments(final MethodInvocationTree node,
                                             final Stream<? extends ExpressionTree> stream) {
            return stream
                .map(e -> extractClassArgument(node, e))
                .toList();
        }

        private List<@Nullable SignatureNode> mapToSignatures(final Stream<? extends ExpressionTree> stream) {
            return stream
                .map(arg -> extractSignature(arg, null))
                .toList();
        }

        private ExpressionTree receiver(MethodInvocationTree invocation) {
            return ((MemberSelectTree) invocation.getMethodSelect()).getExpression();
        }
    }

    // TODO is this needed?
    class HandlesTypeAnnotator extends TypeAnnotator {

        protected HandlesTypeAnnotator() {
            super(MethodHandleAnnotatedTypeFactory.this);
        }
    }

    class SignatureQualifierHierarchy extends ElementQualifierHierarchy {

        protected SignatureQualifierHierarchy(
            final Collection<Class<? extends Annotation>> qualifierClasses,
            final Elements elements) {
            super(qualifierClasses, elements, MethodHandleAnnotatedTypeFactory.this);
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

            // TODO purely string based is insufficient due to e.g., Object == java.lang.Object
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
            final String n1 = AnnotationUtils.annotationName(qualifier1);
            final String n2 = AnnotationUtils.annotationName(qualifier2);
            if (n1.equals(n2)) {
                return switch (n1) {
                    case "org.checkerframework.checker.handles.qual.Signature" -> {
                        final List<String> s1 = getElementValueArray(qualifier1, signatureValueMethod, String.class);
                        final List<String> s2 = getElementValueArray(qualifier2, signatureValueMethod, String.class);
                        final EvaluationContext context =
                            new EvaluationContext(MethodHandleAnnotatedTypeFactory.this, null, TREE_CONTEXT.get());
                        final List<String> combined = Stream.concat(s1.stream(), s2.stream())
                            .map(s -> SignatureParser.INSTANCE.parse(s, context))
                            .map(SignatureType::toString)
                            .distinct()
                            .toList();
                        yield new AnnotationBuilder(getProcessingEnv(), Signature.class)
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
