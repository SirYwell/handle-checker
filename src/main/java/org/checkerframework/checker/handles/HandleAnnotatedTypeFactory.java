package org.checkerframework.checker.handles;

import java.lang.annotation.Annotation;
import java.lang.invoke.VarHandle;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Elements;

import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.IdentifierTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.tree.PrimitiveTypeTree;
import com.sun.source.tree.Tree;
import org.checkerframework.checker.handles.behavior.AccessModeInvokeNode;
import org.checkerframework.checker.handles.behavior.AccessModeTypeNode;
import org.checkerframework.checker.handles.behavior.AccessorNode;
import org.checkerframework.checker.handles.behavior.AppendParameterTypesNode;
import org.checkerframework.checker.handles.behavior.ArrayConstructorNode;
import org.checkerframework.checker.handles.behavior.ArrayElementGetterNode;
import org.checkerframework.checker.handles.behavior.ArrayElementSetterNode;
import org.checkerframework.checker.handles.behavior.ArrayElementVarHandleNode;
import org.checkerframework.checker.handles.behavior.ArrayLengthNode;
import org.checkerframework.checker.handles.behavior.AsFixedArityNode;
import org.checkerframework.checker.handles.behavior.AsTypeNode;
import org.checkerframework.checker.handles.behavior.BehaviorNode;
import org.checkerframework.checker.handles.behavior.BindNode;
import org.checkerframework.checker.handles.behavior.BindToNode;
import org.checkerframework.checker.handles.behavior.BooleanNode;
import org.checkerframework.checker.handles.behavior.ByteArrayViewVarHandleNode;
import org.checkerframework.checker.handles.behavior.ByteBufferViewVarHandleNode;
import org.checkerframework.checker.handles.behavior.CatchExceptionNode;
import org.checkerframework.checker.handles.behavior.ChangeParameterTypeNode;
import org.checkerframework.checker.handles.behavior.ChangeReturnTypeNode;
import org.checkerframework.checker.handles.behavior.ClassNode;
import org.checkerframework.checker.handles.behavior.CollectArgumentsNode;
import org.checkerframework.checker.handles.behavior.CollectCoordinatesNode;
import org.checkerframework.checker.handles.behavior.ConstantNode;
import org.checkerframework.checker.handles.behavior.CountedLoopNode;
import org.checkerframework.checker.handles.behavior.DirectAccessorNode;
import org.checkerframework.checker.handles.behavior.DirectSignatureNode;
import org.checkerframework.checker.handles.behavior.DoWhileLoopNode;
import org.checkerframework.checker.handles.behavior.DropArgumentsNode;
import org.checkerframework.checker.handles.behavior.DropCoordinatesNode;
import org.checkerframework.checker.handles.behavior.DropParameterTypesNode;
import org.checkerframework.checker.handles.behavior.DropReturnNode;
import org.checkerframework.checker.handles.behavior.EmptyNode;
import org.checkerframework.checker.handles.behavior.EraseNode;
import org.checkerframework.checker.handles.behavior.EvaluationContext;
import org.checkerframework.checker.handles.behavior.FilterArgumentsNode;
import org.checkerframework.checker.handles.behavior.FilterCoordinatesNode;
import org.checkerframework.checker.handles.behavior.FilterReturnValueNode;
import org.checkerframework.checker.handles.behavior.FilterValueNode;
import org.checkerframework.checker.handles.behavior.FindConstructorNode;
import org.checkerframework.checker.handles.behavior.FindGetterNode;
import org.checkerframework.checker.handles.behavior.FindSetterNode;
import org.checkerframework.checker.handles.behavior.FindSpecialNode;
import org.checkerframework.checker.handles.behavior.FindStaticGetterNode;
import org.checkerframework.checker.handles.behavior.FindStaticNode;
import org.checkerframework.checker.handles.behavior.FindStaticSetterNode;
import org.checkerframework.checker.handles.behavior.FindVirtualNode;
import org.checkerframework.checker.handles.behavior.FoldArgumentsNode;
import org.checkerframework.checker.handles.behavior.GenericMethodTypeNode;
import org.checkerframework.checker.handles.behavior.GenericNode;
import org.checkerframework.checker.handles.behavior.GuardWithTestNode;
import org.checkerframework.checker.handles.behavior.IdentityNode;
import org.checkerframework.checker.handles.behavior.InsertArgumentsNode;
import org.checkerframework.checker.handles.behavior.InsertCoordinatesNode;
import org.checkerframework.checker.handles.behavior.InsertParameterTypesNode;
import org.checkerframework.checker.handles.behavior.IntNode;
import org.checkerframework.checker.handles.behavior.InvokeExactNode;
import org.checkerframework.checker.handles.behavior.InvokeNode;
import org.checkerframework.checker.handles.behavior.MethodTypeNode;
import org.checkerframework.checker.handles.behavior.PermuteArgumentsNode;
import org.checkerframework.checker.handles.behavior.SignatureNode;
import org.checkerframework.checker.handles.behavior.StringNode;
import org.checkerframework.checker.handles.behavior.TableSwitchNode;
import org.checkerframework.checker.handles.behavior.ThrowExceptionNode;
import org.checkerframework.checker.handles.behavior.ToMethodHandleNode;
import org.checkerframework.checker.handles.behavior.TryFinallyNode;
import org.checkerframework.checker.handles.behavior.TypeNode;
import org.checkerframework.checker.handles.behavior.UnwrapNode;
import org.checkerframework.checker.handles.behavior.WhileLoopNode;
import org.checkerframework.checker.handles.behavior.WithInvokeBehaviorNode;
import org.checkerframework.checker.handles.behavior.WithInvokeExactBehaviorNode;
import org.checkerframework.checker.handles.behavior.WrapNode;
import org.checkerframework.checker.handles.behavior.ZeroNode;
import org.checkerframework.checker.handles.parser.AccessorParser;
import org.checkerframework.checker.handles.parser.SignatureParser;
import org.checkerframework.checker.handles.parser.TypeParser;
import org.checkerframework.checker.handles.qual.Accessor;
import org.checkerframework.checker.handles.qual.HandleBottom;
import org.checkerframework.checker.handles.qual.Signature;
import org.checkerframework.checker.handles.qual.UnknownHandle;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.BooleanType;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.checker.nullness.qual.PolyNull;
import org.checkerframework.common.basetype.BaseAnnotatedTypeFactory;
import org.checkerframework.common.basetype.BaseTypeChecker;
import org.checkerframework.common.reflection.ClassValChecker;
import org.checkerframework.common.reflection.qual.ClassVal;
import org.checkerframework.common.value.ValueChecker;
import org.checkerframework.common.value.qual.BoolVal;
import org.checkerframework.common.value.qual.IntVal;
import org.checkerframework.common.value.qual.StringVal;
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
public class HandleAnnotatedTypeFactory extends BaseAnnotatedTypeFactory {
    private static final ScopedValue<Tree> TREE_CONTEXT = ScopedValue.newInstance();
    private final ExecutableElement signatureValueMethod =
        TreeUtils.getMethod(Signature.class, "value", 0, getProcessingEnv());
    private final ExecutableElement accessorValueMethod =
        TreeUtils.getMethod(Accessor.class, "value", 0, getProcessingEnv());
    private final ExecutableElement classValValueMethod =
        TreeUtils.getMethod(ClassVal.class, "value", 0, getProcessingEnv());
    private final ExecutableElement intValValueMethod =
        TreeUtils.getMethod(IntVal.class, "value", 0, getProcessingEnv());
    private final ExecutableElement boolValValueMethod =
        TreeUtils.getMethod(BoolVal.class, "value", 0, getProcessingEnv());
    private final ExecutableElement stringValValueMethod =
        TreeUtils.getMethod(StringVal.class, "value", 0, getProcessingEnv());

    protected final AnnotationMirror unknownHandle =
        AnnotationBuilder.fromClass(elements, UnknownHandle.class);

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
        ScopedValue.where(TREE_CONTEXT, tree)
            .run(() -> super.addComputedTypeAnnotations(tree, type));
        AnnotationMirror annotation = type.getAnnotation(Signature.class);
        if (annotation != null) {
            final List<String> signatures = getElementValueArray(annotation, signatureValueMethod, String.class);
            final EvaluationContext context = new EvaluationContext(this, type, tree);
            final List<String> list = signatures.stream()
                .map(s -> SignatureParser.INSTANCE.parse(s, context))
                .map(SignatureType::toString)
                .toList();
            final AnnotationMirror replacement = new AnnotationBuilder(getProcessingEnv(), annotation)
                .setValue("value", list)
                .build();
            type.replaceAnnotation(replacement);
        }
        annotation = type.getAnnotation(Accessor.class);
        if (annotation != null) {
            final List<String> signatures = getElementValueArray(annotation, accessorValueMethod, String.class);
            final EvaluationContext context = new EvaluationContext(this, type, tree);
            final List<String> list = signatures.stream()
                .map(s -> AccessorParser.INSTANCE.parse(s, context))
                .map(AccessorType::toString)
                .toList();
            final AnnotationMirror replacement = new AnnotationBuilder(getProcessingEnv(), annotation)
                .setValue("value", list)
                .build();
            type.replaceAnnotation(replacement);
        }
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
        private static final DirectAccessorNode DEFAULT_ACCESSOR = new DirectAccessorNode(List.of());

        protected HandlesTreeAnnotator() {
            super(HandleAnnotatedTypeFactory.this);
        }

        @Override
        public Void visitMethodInvocation(final MethodInvocationTree node,
                                          final AnnotatedTypeMirror annotatedTypeMirror) {
            final BehaviorNode<?> b =
                handleMethodCall(TreeUtils.elementFromUse(node).getEnclosingElement().toString(), node);
            if (b == null) {
                return null;
            }
            b.apply(new EvaluationContext(HandleAnnotatedTypeFactory.this, annotatedTypeMirror, node));
            return super.visitMethodInvocation(node, annotatedTypeMirror);
        }

        private BehaviorNode<?> handleMethodCall(final String receiver, final MethodInvocationTree node) {
            final String identifier = identifier(node);
            if (identifier == null) {
                return null;
            }
            return switch (receiver) {
                case "java.lang.invoke.MethodHandles" -> handleMethodHandlesMethod(identifier, node);
                case "java.lang.invoke.MethodHandle" -> handleMethodHandleMethod(identifier, node);
                case "java.lang.invoke.MethodType" -> handleMethodTypeMethod(identifier, node);
                case "java.lang.invoke.VarHandle" -> handleVarHandleMethod(identifier, node);
                case "java.lang.invoke.MethodHandles.Lookup" -> handleLookupMethod(identifier, node);
                default -> null;
            };
        }

        private static @Nullable String identifier(final MethodInvocationTree node) {
            if (node.getMethodSelect() instanceof MemberSelectTree mst) {
                return mst.getIdentifier().toString();
            } else if (node.getMethodSelect() instanceof IdentifierTree it) {
                return it.getName().toString();
            }
            return null;
        }

        private BehaviorNode<?> handleLookupMethod(final String identifier, final MethodInvocationTree node) {
            return switch (identifier) {
                case "bind" -> new BindNode(
                    extractSignature(node.getArguments().getLast())
                );
                case "findConstructor" -> new FindConstructorNode(
                    extractClassArgument(node, node.getArguments().getFirst()),
                    extractSignature(node.getArguments().getLast())
                );
                case "findGetter" -> new FindGetterNode(
                    extractClassArgument(node, node.getArguments().getFirst()),
                    extractClassArgument(node, node.getArguments().getLast())
                );
                case "findSetter" -> new FindSetterNode(
                    extractClassArgument(node, node.getArguments().getFirst()),
                    extractClassArgument(node, node.getArguments().getLast())
                );
                case "findSpecial" -> new FindSpecialNode(
                    extractClassArgument(node, node.getArguments().getFirst()),
                    new StringNode(List.of()), // TODO
                    extractSignature(node.getArguments().get(2)),
                    extractClassArgument(node, node.getArguments().getLast())
                );
                case "findStatic" -> new FindStaticNode(
                    extractClassArgument(node, node.getArguments().getFirst()),
                    new StringNode(List.of()), // TODO
                    extractSignature(node.getArguments().getLast())
                );
                case "findStaticGetter" -> new FindStaticGetterNode(
                    extractClassArgument(node, node.getArguments().getFirst()),
                    extractClassArgument(node, node.getArguments().getLast())
                );
                case "findStaticSetter" -> new FindStaticSetterNode(
                    extractClassArgument(node, node.getArguments().getFirst()),
                    extractClassArgument(node, node.getArguments().getLast())
                );
                case "findVirtual" -> new FindVirtualNode(
                    extractClassArgument(node, node.getArguments().getFirst()),
                    new StringNode(List.of()), // TODO
                    extractSignature(node.getArguments().getLast())
                );
                default -> null;
            };
        }

        private BehaviorNode<?> handleVarHandleMethod(final String identifier, final MethodInvocationTree node) {
            return switch (identifier) {
                case "accessModeType" -> new AccessModeTypeNode(
                    extractAccessor(receiver(node)),
                    extractAccessMode(node.getArguments().getFirst())
                );
                case "toMethodHandle" -> new ToMethodHandleNode(
                    extractAccessor(receiver(node)),
                    extractAccessMode(node.getArguments().getFirst())
                );
                case "withInvokeBehavior" -> new WithInvokeBehaviorNode(
                    extractAccessor(receiver(node))
                );
                case "withInvokeExactBehavior" -> new WithInvokeExactBehaviorNode(
                    extractAccessor(receiver(node))
                );
                default -> {
                    final VarHandle.AccessMode accessMode;
                    try {
                        accessMode = VarHandle.AccessMode.valueFromMethodName(identifier);
                    } catch (final IllegalArgumentException e) {
                        yield null;
                    }
                    yield new AccessModeInvokeNode(
                        extractAccessor(receiver(node)),
                        accessMode, new SignatureType(staticArgumentTypes(node), staticReturnType(node))
                    );
                }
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

        private List<VarHandle.AccessMode> extractAccessMode(final ExpressionTree argument) {
            final var factory = getTypeFactoryOfSubchecker(ValueChecker.class);
            final AnnotatedTypeMirror type = factory.getAnnotatedType(argument);
            final AnnotationMirror annotation = type.getAnnotation(StringVal.class);
            if (annotation == null) {
                return null;
            }
            final List<String> values = getElementValueArray(annotation, stringValValueMethod, String.class);
            return values.stream().map(VarHandle.AccessMode::valueOf).toList();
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
                case "asFixedArity" -> new AsFixedArityNode(extractSignature(receiver(node)));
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
                    staticReturnType(node),
                    true,
                    true
                );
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
                case "arrayElementVarHandle" ->
                    new ArrayElementVarHandleNode(extractClassArgument(node, node.getArguments().getFirst()));
                case "arrayLength" -> new ArrayLengthNode(extractClassArgument(node, node.getArguments().getFirst()));
                case "byteArrayViewVarHandle" ->
                    new ByteArrayViewVarHandleNode(extractClassArgument(node, node.getArguments().getFirst()));
                case "byteBufferViewVarHandle" ->
                    new ByteBufferViewVarHandleNode(extractClassArgument(node, node.getArguments().getFirst()));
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
                case "collectCoordinates" -> new CollectCoordinatesNode(
                    extractAccessor(node.getArguments().get(0)),
                    extractIntArgument(node.getArguments().get(1)),
                    extractSignature(node.getArguments().get(2))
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
                case "dropCoordinates" -> new DropCoordinatesNode(
                    extractAccessor(node.getArguments().get(0)),
                    extractIntArgument(node.getArguments().get(1)),
                    mapArguments(node, node.getArguments().stream().skip(2))
                );
                case "dropReturn" -> new DropReturnNode(extractSignature(node.getArguments().getFirst()));
                case "empty" -> new EmptyNode(extractSignature(node.getArguments().getFirst()));
                case "filterArguments" -> new FilterArgumentsNode(
                    extractSignature(node.getArguments().get(0)),
                    extractIntArgument(node.getArguments().get(1)),
                    mapToSignatures(node.getArguments().stream().skip(2))
                );
                case "filterCoordinates" -> new FilterCoordinatesNode(
                    extractAccessor(node.getArguments().get(0)),
                    extractIntArgument(node.getArguments().get(1)),
                    mapToSignatures(node.getArguments().stream().skip(2))
                );
                case "filterReturnValue" -> new FilterReturnValueNode(
                    extractSignature(node.getArguments().getFirst()),
                    extractSignature(node.getArguments().getLast())
                );
                case "filterValue" -> new FilterValueNode(
                    extractAccessor(node.getArguments().get(0)),
                    extractSignature(node.getArguments().get(1)),
                    extractSignature(node.getArguments().get(2))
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
                case "insertCoordinates" -> new InsertCoordinatesNode(
                    extractAccessor(node.getArguments().get(0)),
                    extractIntArgument(node.getArguments().get(1)),
                    staticArgumentTypes(node.getArguments().stream().skip(2))
                );
                case "permuteArguments" -> new PermuteArgumentsNode(
                    extractSignature(node.getArguments().get(0)),
                    extractSignature(node.getArguments().get(1)),
                    List.of() // TODO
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
            final List<SignatureType> normalized = toSignature(node, type, annotation).toList();
            return new DirectSignatureNode(normalized);
        }

        private @PolyNull AccessorNode extractAccessor(final ExpressionTree node,
                                                       @PolyNull AccessorNode defaultValue) {
            final AnnotatedTypeMirror type = getAnnotatedType(node);
            final AnnotationMirror annotation = type.getAnnotation(Accessor.class);
            if (annotation == null) {
                return defaultValue;
            }
            final EvaluationContext context = new EvaluationContext(HandleAnnotatedTypeFactory.this, type, node);
            final List<String> raw = getElementValueArray(annotation, accessorValueMethod, String.class);
            final List<AccessorType> normalized = raw.stream()
                .map(value -> AccessorParser.INSTANCE.parse(value, context))
                .toList();
            return new DirectAccessorNode(normalized);
        }

        private SignatureNode extractSignature(final ExpressionTree node) {
            return extractSignature(node, DEFAULT_SIGNATURE);
        }

        private AccessorNode extractAccessor(final ExpressionTree node) {
            return extractAccessor(node, DEFAULT_ACCESSOR);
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
                return new ClassNode(List.of()); // TODO handle not present
            }
            final EvaluationContext context = new EvaluationContext(HandleAnnotatedTypeFactory.this, type, node);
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
                            new EvaluationContext(HandleAnnotatedTypeFactory.this, null, getVisitorTreePath().getLeaf() );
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
                            new EvaluationContext(HandleAnnotatedTypeFactory.this, null, getVisitorTreePath().getLeaf());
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
