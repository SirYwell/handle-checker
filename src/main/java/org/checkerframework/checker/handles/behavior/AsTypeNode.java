package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.javacutil.TypesUtils;

import javax.annotation.Nullable;
import javax.lang.model.type.ArrayType;
import javax.lang.model.type.PrimitiveType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

public record AsTypeNode(
    BehaviorNode<SignatureType> receiver,
    BehaviorNode<SignatureType> newType
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<SignatureType> receiverResult = receiver().evaluate(context);
        EvaluationResult<SignatureType> newTypeResult = newType().evaluate(context);
        if (EvaluationResult.anyIllegal(receiverResult, newTypeResult)) {
            return IllegalResult.SIGNATURE;
        }
        if (receiverResult instanceof UnknownResult<SignatureType>
            || newTypeResult instanceof UnknownResult<SignatureType>) {
            context.error("methodhandle.astype");
            return IllegalResult.SIGNATURE;
        }
        List<SignatureType> receiver = receiverResult.toList();
        List<SignatureType> newType = newTypeResult.toList();
        Stream.Builder<SignatureType> result = Stream.builder();
        for (final SignatureType r : receiver) {
            for (final SignatureType n : newType) {
                if (!asType(r, n, result, context)) {
                    context.error("methodhandle.astype");
                    return IllegalResult.SIGNATURE;
                }
            }
        }
        return NormalResult.signature(result.build());
    }

    private boolean asType(final SignatureType receiver, final SignatureType newType,
                           final Stream.Builder<SignatureType> result, final EvaluationContext context) {
        final List<ClassType> oldParams = receiver.parameterTypes();
        final List<ClassType> newParams = newType.parameterTypes();
        int toCompare;
        if (receiver.variadic()) {
            toCompare = oldParams.size() - 1;
            if (varargsIncompatible(oldParams.get(toCompare), newParams, context.processingEnv().getTypeUtils())) {
                return false;
            }
        } else {
            toCompare = oldParams.size();
        }
        if (newParams.size() < toCompare) {
            return false;
        }
        final Types types = context.processingEnv().getTypeUtils();
        if (asType(receiver.returnType(), newType.returnType(), types) == null) {
            return false;
        }
        for (int i = 0; i < toCompare; i++) {
            final ClassType oldParam = oldParams.get(i);
            final ClassType newParam = newParams.get(i);
            final ClassType asType = asType(newParam, oldParam, types);
            if (asType == null) {
                return false;
            }
        }
        result.add(newType);
        return true;
    }

    private boolean varargsIncompatible(ClassType last, List<ClassType> classTypes, Types types) {
        if (last.type().getKind() != TypeKind.ARRAY) {
            throw new IllegalArgumentException("last must be an array type");
        }
        if (classTypes.isEmpty()) {
            return false; // no argument provided, like "new T[0]"
        }
        if (classTypes.size() == 1 && classTypes.getFirst().isSameType(last, types)) {
            return false; // definitely not incompatible
        }
        ClassType oldParam = new ClassType(((ArrayType) last.type()).getComponentType());
        for (ClassType newParam : classTypes) {
            if (asType(newParam, oldParam, types) == null) {
                return true; // found something incompatible
            }
        }
        return false;
    }

    private @Nullable ClassType asType(final ClassType t0, final ClassType t1, final Types types) {
        if (t0.isSameType(t1, types)) {
            return t0;
        }
        final boolean t0Primitive = TypesUtils.isPrimitive(t0.type());
        final boolean t1Primitive = TypesUtils.isPrimitive(t1.type());
        if (t1.type().getKind() == TypeKind.VOID) {
            // If the return type T1 is marked as void, any returned value is discarded.
            return t1;
        }
        if (t0.type().getKind() == TypeKind.VOID) {
            // If the return type T0 is void and T1 a reference, a null value is introduced.
            // If the return type T0 is void and T1 a primitive, a zero value is introduced.
            return t1;
        }
        if (!t0Primitive && !t1Primitive) {
            // If T0 and T1 are references, then a cast to T1 is applied.
            return t1;
        }
        if (t0Primitive && t1Primitive) {
            // If T0 and T1 are primitives, then a Java method invocation conversion (JLS 5.3) is applied, if one exists.
            if (isWideningPrimitiveConversion(t0.type().getKind(), t1.type().getKind())) {
                return t1;
            }
            return null;
        }
        if (t0Primitive) {
            // If T0 is a primitive and T1 a reference, a Java casting conversion (JLS 5.5) is applied if one exists.
            if (types.isSubtype(types.boxedClass((PrimitiveType) t0.type()).asType(), t1.type())) {
                return t1;
            }
            return null;
        }
        // t1 is primitive
        if (types.isAssignable(t1.type(), t0.type())) {
            // If T0 is a reference and T1 a primitive, an unboxing conversion will be applied at runtime,
            // possibly followed by a Java method invocation conversion (JLS 5.3) on the primitive value.
            return t1;

        }
        return null;
    }

    private boolean isWideningPrimitiveConversion(TypeKind from, TypeKind to) {
        return switch (from) {
            case BYTE ->
                Set.of(TypeKind.SHORT, TypeKind.INT, TypeKind.LONG, TypeKind.FLOAT, TypeKind.DOUBLE).contains(to);
            case SHORT, CHAR -> Set.of(TypeKind.INT, TypeKind.LONG, TypeKind.FLOAT, TypeKind.DOUBLE).contains(to);
            case INT -> Set.of(TypeKind.LONG, TypeKind.FLOAT, TypeKind.DOUBLE).contains(to);
            case LONG -> Set.of(TypeKind.FLOAT, TypeKind.DOUBLE).contains(to);
            case FLOAT -> Objects.equals(TypeKind.DOUBLE, to);
            case DOUBLE -> false;
            default -> throw new AssertionError("Unexpected type kind: " + from);
        };
    }
}
