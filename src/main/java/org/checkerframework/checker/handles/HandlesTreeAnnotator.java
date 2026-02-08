package org.checkerframework.checker.handles;

import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.IdentifierTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.tree.PrimitiveTypeTree;
import org.checkerframework.checker.handles.behavior.AccessModeInvokeNode;
import org.checkerframework.checker.handles.behavior.AccessModeTypeNode;
import org.checkerframework.checker.handles.behavior.AppendParameterTypesNode;
import org.checkerframework.checker.handles.behavior.ArrayConstructorNode;
import org.checkerframework.checker.handles.behavior.ArrayElementGetterNode;
import org.checkerframework.checker.handles.behavior.ArrayElementSetterNode;
import org.checkerframework.checker.handles.behavior.ArrayElementVarHandleFromMemoryLayoutNode;
import org.checkerframework.checker.handles.behavior.ArrayElementVarHandleNode;
import org.checkerframework.checker.handles.behavior.ArrayLengthNode;
import org.checkerframework.checker.handles.behavior.AsCollectorNode;
import org.checkerframework.checker.handles.behavior.AsFixedArityNode;
import org.checkerframework.checker.handles.behavior.AsSpreaderNode;
import org.checkerframework.checker.handles.behavior.AsTypeNode;
import org.checkerframework.checker.handles.behavior.AsVarargsCollectorNode;
import org.checkerframework.checker.handles.behavior.BehaviorNode;
import org.checkerframework.checker.handles.behavior.BindNode;
import org.checkerframework.checker.handles.behavior.BindToNode;
import org.checkerframework.checker.handles.behavior.ByteArrayViewVarHandleNode;
import org.checkerframework.checker.handles.behavior.ByteBufferViewVarHandleNode;
import org.checkerframework.checker.handles.behavior.CatchExceptionNode;
import org.checkerframework.checker.handles.behavior.ChangeParameterTypeNode;
import org.checkerframework.checker.handles.behavior.ChangeReturnTypeNode;
import org.checkerframework.checker.handles.behavior.CollectArgumentsNode;
import org.checkerframework.checker.handles.behavior.CollectCoordinatesNode;
import org.checkerframework.checker.handles.behavior.ConstantNode;
import org.checkerframework.checker.handles.behavior.CountedLoopNode;
import org.checkerframework.checker.handles.behavior.DoWhileLoopNode;
import org.checkerframework.checker.handles.behavior.DowncallHandleNode;
import org.checkerframework.checker.handles.behavior.DropArgumentsNode;
import org.checkerframework.checker.handles.behavior.DropCoordinatesNode;
import org.checkerframework.checker.handles.behavior.DropParameterTypesNode;
import org.checkerframework.checker.handles.behavior.DropReturnNode;
import org.checkerframework.checker.handles.behavior.EmptyNode;
import org.checkerframework.checker.handles.behavior.EraseNode;
import org.checkerframework.checker.handles.behavior.FilterArgumentsNode;
import org.checkerframework.checker.handles.behavior.FilterCoordinatesNode;
import org.checkerframework.checker.handles.behavior.FilterReturnValueNode;
import org.checkerframework.checker.handles.behavior.FilterValueNode;
import org.checkerframework.checker.handles.behavior.FindConstructorNode;
import org.checkerframework.checker.handles.behavior.FindGetterNode;
import org.checkerframework.checker.handles.behavior.FindSetterNode;
import org.checkerframework.checker.handles.behavior.FindStaticGetterNode;
import org.checkerframework.checker.handles.behavior.FindStaticNode;
import org.checkerframework.checker.handles.behavior.FindStaticSetterNode;
import org.checkerframework.checker.handles.behavior.FindStaticVarHandle;
import org.checkerframework.checker.handles.behavior.FindVarHandle;
import org.checkerframework.checker.handles.behavior.FindVirtualNode;
import org.checkerframework.checker.handles.behavior.FoldArgumentsNode;
import org.checkerframework.checker.handles.behavior.GenericMethodTypeNode;
import org.checkerframework.checker.handles.behavior.GenericNode;
import org.checkerframework.checker.handles.behavior.GuardWithTestNode;
import org.checkerframework.checker.handles.behavior.IdentityNode;
import org.checkerframework.checker.handles.behavior.InsertArgumentsNode;
import org.checkerframework.checker.handles.behavior.InsertCoordinatesNode;
import org.checkerframework.checker.handles.behavior.InsertParameterTypesNode;
import org.checkerframework.checker.handles.behavior.InvokeExactNode;
import org.checkerframework.checker.handles.behavior.InvokeNode;
import org.checkerframework.checker.handles.behavior.IteratedLoopNode;
import org.checkerframework.checker.handles.behavior.MethodTypeNode;
import org.checkerframework.checker.handles.behavior.NormalNode;
import org.checkerframework.checker.handles.behavior.PermuteArgumentsNode;
import org.checkerframework.checker.handles.behavior.SpecialResultNode;
import org.checkerframework.checker.handles.behavior.TableSwitchNode;
import org.checkerframework.checker.handles.behavior.ThrowExceptionNode;
import org.checkerframework.checker.handles.behavior.ToMethodHandleNode;
import org.checkerframework.checker.handles.behavior.ToMethodTypeNode;
import org.checkerframework.checker.handles.behavior.TryFinallyNode;
import org.checkerframework.checker.handles.behavior.TypeNode;
import org.checkerframework.checker.handles.behavior.UnwrapNode;
import org.checkerframework.checker.handles.behavior.VarHandleNode;
import org.checkerframework.checker.handles.behavior.WhileLoopNode;
import org.checkerframework.checker.handles.behavior.WithInvokeBehaviorNode;
import org.checkerframework.checker.handles.behavior.WithInvokeExactBehaviorNode;
import org.checkerframework.checker.handles.behavior.WithVarargsNode;
import org.checkerframework.checker.handles.behavior.WrapNode;
import org.checkerframework.checker.handles.behavior.ZeroNode;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.parser.TypeParser;
import org.checkerframework.checker.handles.qual.UnknownHandle;
import org.checkerframework.checker.handles.qual.UnknownLayout;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.BooleanType;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.DescriptorType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.PathElementType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.type.StringType;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.common.reflection.ClassValChecker;
import org.checkerframework.common.reflection.qual.ClassBound;
import org.checkerframework.common.reflection.qual.ClassVal;
import org.checkerframework.common.reflection.qual.UnknownClass;
import org.checkerframework.common.value.ValueChecker;
import org.checkerframework.common.value.qual.BoolVal;
import org.checkerframework.common.value.qual.IntRange;
import org.checkerframework.common.value.qual.IntVal;
import org.checkerframework.common.value.qual.StringVal;
import org.checkerframework.common.value.qual.UnknownVal;
import org.checkerframework.framework.type.AnnotatedTypeMirror;
import org.checkerframework.framework.type.treeannotator.TreeAnnotator;
import org.checkerframework.javacutil.ElementUtils;
import org.checkerframework.javacutil.TreeUtils;
import org.checkerframework.javacutil.TypesUtils;

import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.type.TypeKind;
import java.lang.invoke.VarHandle;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.checkerframework.checker.handles.util.AnnotatorSupport.extractType;
import static org.checkerframework.javacutil.AnnotationUtils.getElementValueArray;

class HandlesTreeAnnotator extends TreeAnnotator {

    private static final BehaviorNode<SignatureType> UNKNOWN_SIGNATURE = new SpecialResultNode<>(UnknownResult.SIGNATURE);
    private static final BehaviorNode<AccessorType> UNKNOWN_ACCESSOR = new SpecialResultNode<>(UnknownResult.ACCESSOR);
    private static final BehaviorNode<DescriptorType> UNKNOWN_DESCRIPTOR = new SpecialResultNode<>(UnknownResult.DESCRIPTOR);
    private static final BehaviorNode<ClassType> UNKNOWN_CLASS = new SpecialResultNode<>(UnknownResult.CLASS);
    private static final BehaviorNode<IntType> UNKNOWN_INT = new SpecialResultNode<>(UnknownResult.INT);
    private static final BehaviorNode<BooleanType> UNKNOWN_BOOL = new SpecialResultNode<>(UnknownResult.BOOL);
    private static final BehaviorNode<StringType> UNKNOWN_STRING = new SpecialResultNode<>(UnknownResult.STRING);

    private static final BehaviorNode<SignatureType> NO_SIGNATURE = new SpecialResultNode<>(IllegalResult.SIGNATURE);
    private static final BehaviorNode<AccessorType> NO_ACCESSOR = new SpecialResultNode<>(IllegalResult.ACCESSOR);
    private static final BehaviorNode<DescriptorType> NO_DESCRIPTOR = new SpecialResultNode<>(IllegalResult.DESCRIPTOR);
    private static final BehaviorNode<ClassType> NO_CLASS = new SpecialResultNode<>(IllegalResult.CLASS);
    private static final BehaviorNode<IntType> NO_INT = new SpecialResultNode<>(IllegalResult.INT);
    private static final BehaviorNode<BooleanType> NO_BOOL = new SpecialResultNode<>(IllegalResult.BOOL);

    protected HandlesTreeAnnotator(final HandleAnnotatedTypeFactory handleAnnotatedTypeFactory) {
        super(handleAnnotatedTypeFactory);
    }

    private HandleAnnotatedTypeFactory factory() {
        return (HandleAnnotatedTypeFactory) this.atypeFactory;
    }

    @Override
    public Void visitMethodInvocation(final MethodInvocationTree node,
                                      final AnnotatedTypeMirror annotatedTypeMirror) {
        final BehaviorNode<?> b =
            handleMethodCall(getSuperTypeContainingMethod(node).toString(), node);
        if (b == null) {
            return null;
        }
        b.apply(new EvaluationContext(factory(), annotatedTypeMirror, node));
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
            case "java.lang.foreign.FunctionDescriptor" -> handleFunctionDescriptorMethod(identifier, node);
            case "java.lang.foreign.MemoryLayout", "java.lang.foreign.ValueLayout" ->
                handleMemoryLayoutMethod(identifier, node);
            case "java.lang.foreign.Linker" -> handleLinkerMethod(identifier, node);
            default -> null;
        };
    }

    private Element getSuperTypeContainingMethod(MethodInvocationTree node) {
        ExecutableElement direct = TreeUtils.elementFromUse(node);
        Set<? extends ExecutableElement> overriddenMethods = ElementUtils.getOverriddenMethods(direct, factory().types);
        return overriddenMethods.stream()
            .map(ExecutableElement::getEnclosingElement)
            .reduce(direct.getEnclosingElement(), (a, b) -> factory().types.isSubtype(a.asType(), b.asType()) ? b : a);
    }

    private BehaviorNode<?> handleMemoryLayoutMethod(String identifier, MethodInvocationTree node) {
        return switch (identifier) {
            case "arrayElementVarHandle" -> new ArrayElementVarHandleFromMemoryLayoutNode(
                extractLayout(receiver(node)),
                mapPath(node.getArguments())
            );
            case "varHandle" -> new VarHandleNode(
                extractLayout(receiver(node)),
                mapPath(node.getArguments())
            );
            default -> null;
        };
    }

    private BehaviorNode<LayoutType> extractLayout(ExpressionTree expr) {
        LayoutAnnotatedTypeFactory layoutFactory = factory().getTypeFactoryOfSubchecker(LayoutChecker.class);
        return layoutFactory.extractLayout(expr);
    }

    private List<BehaviorNode<PathElementType>> mapPath(List<? extends ExpressionTree> arguments) {
        LayoutAnnotatedTypeFactory layoutFactory = factory().getTypeFactoryOfSubchecker(LayoutChecker.class);
        return layoutFactory.mapPathElements(arguments);
    }

    private BehaviorNode<?> handleLinkerMethod(String identifier, MethodInvocationTree node) {
        return switch (identifier) {
            case "downcallHandle" -> {
                int size = TreeUtils.elementFromUse(node).getParameters().size();
                var descriptor = extractDescriptor(node.getArguments().get(size - 2));
                yield new DowncallHandleNode(descriptor, size == 3);
            }
            default -> null;
        };
    }

    private BehaviorNode<?> handleFunctionDescriptorMethod(String identifier, MethodInvocationTree node) {
        return switch (identifier) {
            case "toMethodType" -> new ToMethodTypeNode(
                extractDescriptor(receiver(node))
            );
            default -> null;
        };
    }

    static @Nullable String identifier(final MethodInvocationTree node) {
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
            case "findStatic" -> new FindStaticNode(
                extractClassArgument(node, node.getArguments().getFirst()),
                UNKNOWN_STRING, // TODO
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
            case "findStaticVarHandle" -> new FindStaticVarHandle(
                extractClassArgument(node, node.getArguments().getFirst()),
                UNKNOWN_STRING, // TODO
                extractClassArgument(node, node.getArguments().getLast())
            );
            case "findVarHandle" -> new FindVarHandle(
                extractClassArgument(node, node.getArguments().getFirst()),
                UNKNOWN_STRING, // TODO
                extractClassArgument(node, node.getArguments().getLast())
            );
            case "findVirtual" -> new FindVirtualNode(
                extractClassArgument(node, node.getArguments().getFirst()),
                UNKNOWN_STRING, // TODO
                extractSignature(node.getArguments().getLast())
            );
            default -> null;
        };
    }

    private BehaviorNode<?> handleVarHandleMethod(final String identifier, final MethodInvocationTree node) {
        return switch (identifier) {
            case "accessModeType" -> new AccessModeTypeNode(
                extractAccessor(receiver(node)),
                extractAccessMode(node.getArguments().getFirst()),
                false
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
                final List<BehaviorNode<ClassType>> arguments = mapArguments(node);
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
                BehaviorNode<BooleanType> finalArray;
                if (node.getArguments().size() == 1) {
                    finalArray = new NormalNode<>(BooleanType.class, List.of(BooleanType.FALSE));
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
        final var factory = factory().getTypeFactoryOfSubchecker(ValueChecker.class);
        final AnnotatedTypeMirror type = factory.getAnnotatedType(argument);
        final AnnotationMirror annotation = type.getAnnotation(StringVal.class);
        if (annotation == null) {
            if (type.hasAnnotation(UnknownVal.class)) {
                return List.of(VarHandle.AccessMode.values());
            }
            return List.of();
        }
        final List<String> values =
            getElementValueArray(annotation, factory().stringValValueMethod, String.class);
        return values.stream().map(VarHandle.AccessMode::valueOf).toList();
    }

    private BehaviorNode<BooleanType> extractBooleanArgument(ExpressionTree argument) {
        final var factory = factory().getTypeFactoryOfSubchecker(ValueChecker.class);
        final AnnotatedTypeMirror type = factory.getAnnotatedType(argument);
        final AnnotationMirror annotation = type.getAnnotation(BoolVal.class);
        if (annotation == null) {
            if (type.hasAnnotation(UnknownVal.class)) {
                return UNKNOWN_BOOL;
            }
            return NO_BOOL;
        }
        final List<Boolean> boolValues =
            getElementValueArray(annotation, factory().boolValValueMethod, Boolean.class);
        final List<BooleanType> list = new ArrayList<>();
        for (final Boolean boolValue : boolValues) {
            list.add(boolValue ? BooleanType.TRUE : BooleanType.FALSE);
        }
        return new NormalNode<>(BooleanType.class, list);
    }

    private BehaviorNode<IntType> extractIntArgument(final ExpressionTree argument) {
        final var factory = factory().getTypeFactoryOfSubchecker(ValueChecker.class);
        final AnnotatedTypeMirror type = factory.getAnnotatedType(argument);
        final AnnotationMirror annotation = type.getAnnotation(IntVal.class);
        if (annotation == null) {
            if (type.hasAnnotation(UnknownVal.class) || type.hasAnnotation(IntRange.class)) {
                return UNKNOWN_INT;
            }
            return NO_INT;
        }
        final List<Long> intValues =
            getElementValueArray(annotation, factory().intValValueMethod, Long.class);
        final List<IntType> list = new ArrayList<>();
        for (final Long intValue : intValues) {
            if (intValue < Integer.MIN_VALUE || intValue > Integer.MAX_VALUE) {
                return NO_INT;
            }
            list.add(new IntType(intValue.intValue()));
        }
        return new NormalNode<>(IntType.class, list);
    }

    private BehaviorNode<?> handleMethodHandleMethod(final String identifier, final MethodInvocationTree node) {
        return switch (identifier) {
            case "asCollector" -> new AsCollectorNode(
                extractSignature(receiver(node)),
                node.getArguments().size() == 3 ? extractIntArgument(node.getArguments().getFirst()) : null,
                extractClassArgument(node, node.getArguments().get(node.getArguments().size() == 3 ? 1 : 0)),
                extractIntArgument(node.getArguments().getLast())
            );
            case "asFixedArity" -> new AsFixedArityNode(extractSignature(receiver(node)));
            case "asSpreader" -> new AsSpreaderNode(
                extractSignature(receiver(node)),
                node.getArguments().size() == 3 ? extractIntArgument(node.getArguments().getFirst()) : null,
                extractClassArgument(node, node.getArguments().get(node.getArguments().size() == 3 ? 1 : 0)),
                extractIntArgument(node.getArguments().getLast())
            );
            case "asVarargsCollector" -> new AsVarargsCollectorNode(
                extractSignature(receiver(node)),
                extractClassArgument(node, node.getArguments().getFirst())
            );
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
            case "withVarargs" -> new WithVarargsNode(
                extractSignature(receiver(node)),
                extractBooleanArgument(node.getArguments().getFirst())
            );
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
                var s0 = extractSignature(node.getArguments().get(0));
                var s1 = extractSignature(node.getArguments().get(1));
                var s2 = extractSignature(node.getArguments().get(2));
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
                BehaviorNode<IntType> pos;
                if (node.getArguments().size() == 2) {
                    pos = new NormalNode<>(IntType.class, List.of(new IntType(0)));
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
            case "iteratedLoop" -> new IteratedLoopNode(
                extractSignature(node.getArguments().get(0)),
                extractSignature(node.getArguments().get(1)),
                extractSignature(node.getArguments().get(2))
            );
            case "permuteArguments" -> new PermuteArgumentsNode(
                extractSignature(node.getArguments().get(0)),
                extractSignature(node.getArguments().get(1)),
                mapToInts(node.getArguments().stream().skip(2))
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

    private List<BehaviorNode<IntType>> mapToInts(Stream<? extends ExpressionTree> expressions) {
        return expressions.map(this::extractIntArgument).toList();
    }

    private ClassType extractStaticType(final List<? extends ExpressionTree> arguments, int index) {
        final ExpressionTree expressionTree = arguments.get(index);
        final AnnotatedTypeMirror type = factory().getAnnotatedType(expressionTree);
        return new ClassType(type.getUnderlyingType());
    }

    private BehaviorNode<SignatureType> extractSignature(ExpressionTree node) {
        return extractType(factory(), node, UnknownHandle.class, UNKNOWN_SIGNATURE, NO_SIGNATURE, SignatureType.class);
    }

    private BehaviorNode<AccessorType> extractAccessor(ExpressionTree node) {
        return extractType(factory(), node, UnknownHandle.class, UNKNOWN_ACCESSOR, NO_ACCESSOR, AccessorType.class);
    }

    private BehaviorNode<DescriptorType> extractDescriptor(ExpressionTree node) {
        var lf = factory().getTypeFactoryOfSubchecker(LayoutChecker.class);
        return extractType(lf, node, UnknownLayout.class, UNKNOWN_DESCRIPTOR, NO_DESCRIPTOR, DescriptorType.class);
    }

    private BehaviorNode<ClassType> extractClassArgument(final MethodInvocationTree node,
                                                         final ExpressionTree expressionTree) {
        final var classValATF = factory().getTypeFactoryOfSubchecker(ClassValChecker.class);
        final AnnotatedTypeMirror type = classValATF.getAnnotatedType(expressionTree);
        final AnnotationMirror annotation = type.getAnnotation(ClassVal.class);
        if (annotation == null) {
            // TODO properly deal with void types
            if (expressionTree instanceof MemberSelectTree mst
                && mst.getExpression() instanceof PrimitiveTypeTree ptt
                && ptt.getPrimitiveTypeKind() == TypeKind.VOID
            ) {
                return new NormalNode<>(
                    ClassType.class,
                    List.of(new ClassType(factory().getProcessingEnv().getTypeUtils().getNoType(TypeKind.VOID)))
                );
            }
            if (type.hasAnnotation(UnknownClass.class) || type.hasAnnotation(ClassBound.class)) {
                return UNKNOWN_CLASS;
            }
            return NO_CLASS;
        }
        final var context = new EvaluationContext(factory(), type, node);
        final List<ClassType> classTypes =
            getElementValueArray(annotation, factory().classValValueMethod, String.class)
                .stream()
                .<ClassType>mapMulti((r, down) -> {
                    try {
                        down.accept(TypeParser.INSTANCE.parse(r, context));
                    } catch (Exception _) {
                        // ignore types that cannot be parsed
                    }
                })
                .toList();
        return new NormalNode<>(ClassType.class, classTypes);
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

    private List<BehaviorNode<ClassType>> mapArguments(final MethodInvocationTree node) {
        final Stream<? extends ExpressionTree> stream = node.getArguments().stream();
        return mapArguments(node, stream);
    }

    private List<BehaviorNode<ClassType>> mapArguments(final MethodInvocationTree node,
                                                       final Stream<? extends ExpressionTree> stream) {
        return stream
            .map(e -> extractClassArgument(node, e))
            .toList();
    }

    private List<BehaviorNode<SignatureType>> mapToSignatures(final Stream<? extends ExpressionTree> stream) {
        return stream
            .map(this::extractSignature)
            .toList();
    }

    private ExpressionTree receiver(MethodInvocationTree invocation) {
        return ((MemberSelectTree) invocation.getMethodSelect()).getExpression();
    }
}
