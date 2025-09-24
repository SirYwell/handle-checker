package org.checkerframework.checker.handles.behavior;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import javax.lang.model.type.ArrayType;
import javax.lang.model.type.DeclaredType;

import org.checkerframework.checker.handles.type.BooleanType;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.javacutil.TypesUtils;

public record GenericMethodTypeNode(IntNode paramCount, BooleanNode finalArray) implements BehaviorNode<SignatureType> {
    @Override
    public void apply(final EvaluationContext context) {
        final Stream<SignatureType> stream = evaluate(context);
        replaceSignature(context, stream);
    }

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final DeclaredType objectTypeMirror = TypesUtils.getObjectTypeMirror(context.processingEnv());
        final ArrayType arrayObjectType =
            TypesUtils.createArrayType(objectTypeMirror, context.processingEnv().getTypeUtils());
        final ClassType objectType = new ClassType(objectTypeMirror);
        final ClassType arrayType = new ClassType(arrayObjectType);
        final boolean hasTrue = finalArray().evaluate(context).anyMatch(it -> it == BooleanType.TRUE);
        final int paramLimit = hasTrue ? 254 : 255;
        if (paramCount().evaluate(context).anyMatch(it -> it.value() < 0 || it.value() > paramLimit)) {
            context.checker().reportError(context.tree(), "methodtype.parameter.count");
            return Stream.empty();
        }
        return paramCount().evaluate(context)
            .flatMap(it -> finalArray()
                .evaluate(context)
                .map(bt -> createGeneric(it, bt, objectType, arrayType))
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
