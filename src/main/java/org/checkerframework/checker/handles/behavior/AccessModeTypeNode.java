package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.stream.Stream;

/// Empty accessModes list means unknown
public record AccessModeTypeNode(AccessorNode receiver, List<VarHandle.AccessMode> accessModes, boolean ignoreEmpty)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final List<AccessorType> receiver = receiver().evaluate(context).toList();
        if (!ignoreEmpty() && context.failIfAnyUnknown(receiver)) {
            return Stream.empty();
        }
        // if access mode is unknown, we'll just get all of them
        Stream.Builder<SignatureType> result = Stream.builder();
        for (final VarHandle.AccessMode accessMode : accessModes()) {
            final AccessType accessType = AccessType.fromVarHandleAccessMode(accessMode);
            for (final AccessorType accessorType : receiver) {
                List<ClassType> classTypes = accessorType.coordinateTypes();
                final ClassType variableType = accessorType.variableType();
                ClassType retType = switch (accessType) {
                    case GET, COMPARE_AND_EXCHANGE, GET_AND_UPDATE -> variableType;
                    case SET -> new ClassType(context.voidType());
                    case COMPARE_AND_SET -> new ClassType(context.booleanType());
                };
                classTypes = switch (accessType) {
                    case GET -> classTypes;
                    case SET, GET_AND_UPDATE -> CollectionSupport.append(classTypes, variableType);
                    case COMPARE_AND_SET, COMPARE_AND_EXCHANGE ->
                        CollectionSupport.append(classTypes, variableType, variableType);
                };
                result.add(new SignatureType(classTypes, retType));
            }
        }
        return result.build();
    }

    enum AccessType {
        GET, SET, COMPARE_AND_SET, COMPARE_AND_EXCHANGE, GET_AND_UPDATE,
        ;

        static AccessType fromVarHandleAccessMode(final VarHandle.AccessMode accessMode) {
            return switch (accessMode) {
                // AccessType.GET
                case GET, GET_VOLATILE, GET_ACQUIRE, GET_OPAQUE -> GET;
                // AccessType.SET
                case SET, SET_VOLATILE, SET_RELEASE, SET_OPAQUE -> SET;
                // AccessType.COMPARE_AND_SET
                case COMPARE_AND_SET,
                     WEAK_COMPARE_AND_SET_PLAIN, WEAK_COMPARE_AND_SET,
                     WEAK_COMPARE_AND_SET_ACQUIRE, WEAK_COMPARE_AND_SET_RELEASE -> COMPARE_AND_SET;
                // AccessType.COMPARE_AND_EXCHANGE
                case COMPARE_AND_EXCHANGE, COMPARE_AND_EXCHANGE_ACQUIRE, COMPARE_AND_EXCHANGE_RELEASE ->
                    COMPARE_AND_EXCHANGE;
                // AccessType.GET_AND_UPDATE
                case GET_AND_SET, GET_AND_SET_ACQUIRE, GET_AND_SET_RELEASE,
                     GET_AND_ADD, GET_AND_ADD_ACQUIRE, GET_AND_ADD_RELEASE,
                     GET_AND_BITWISE_OR, GET_AND_BITWISE_OR_ACQUIRE, GET_AND_BITWISE_OR_RELEASE,
                     GET_AND_BITWISE_AND, GET_AND_BITWISE_AND_ACQUIRE, GET_AND_BITWISE_AND_RELEASE,
                     GET_AND_BITWISE_XOR, GET_AND_BITWISE_XOR_ACQUIRE, GET_AND_BITWISE_XOR_RELEASE -> GET_AND_UPDATE;

            };
        }
    }
}
