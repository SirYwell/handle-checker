package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.BooleanType;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.CollectionSupport;
import org.checkerframework.javacutil.TypesUtils;

import javax.lang.model.type.ArrayType;
import javax.lang.model.type.DeclaredType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public record GenericMethodTypeNode(IntNode paramCount, BooleanNode finalArray) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        List<IntType> paramCount = paramCount().evaluate(context).toList();
        List<BooleanType> finalArray = finalArray().evaluate(context).toList();
        if (context.failIfAnyUnknown(paramCount, finalArray)) {
            return Stream.empty();
        }
        final DeclaredType objectTypeMirror = TypesUtils.getObjectTypeMirror(context.processingEnv());
        final ArrayType arrayObjectType =
            TypesUtils.createArrayType(objectTypeMirror, context.processingEnv().getTypeUtils());
        final ClassType objectType = new ClassType(objectTypeMirror);
        final ClassType arrayType = new ClassType(arrayObjectType);
        final boolean hasTrue = CollectionSupport.any(finalArray, it -> it == BooleanType.TRUE);
        final int paramLimit = hasTrue ? 254 : 255;
        if (CollectionSupport.any(paramCount, it -> it.value() < 0 || it.value() > paramLimit)) {
            context.checker().reportError(context.tree(), "methodtype.parameter.count");
            return Stream.empty();
        }
        return CollectionSupport.crossProduct(
            paramCount,
            finalArray,
            (it, bt) -> createGeneric(it, bt, objectType, arrayType)
        );
    }

    private SignatureType createGeneric(final IntType it, final BooleanType bt, final ClassType objectType,
                                        final ClassType arrayType) {
        List<ClassType> parameterTypes = new ArrayList<>(Collections.nCopies(it.value(), objectType));
        if (bt == BooleanType.TRUE) {
            parameterTypes.add(arrayType);
        }
        return new SignatureType(parameterTypes, objectType);
    }
}
