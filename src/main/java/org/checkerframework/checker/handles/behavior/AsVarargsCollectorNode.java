package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import javax.lang.model.type.TypeKind;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public record AsVarargsCollectorNode(SignatureNode signatureNode, ClassNode arrayType) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        List<SignatureType> signature = signatureNode().evaluate(context).toList();
        List<ClassType> arrayType = arrayType().evaluate(context).toList();
        if (context.failIfAnyUnknown(signature, arrayType)) {
            return Stream.empty();
        }
        Stream.Builder<SignatureType> result = Stream.builder();
        for (SignatureType sig : signature) {
            for (ClassType at : arrayType) {
                if (!asVarargsCollector(context, sig, at, result)) {
                    return Stream.empty();
                }
            }
        }
        return result.build();
    }

    static boolean asVarargsCollector(EvaluationContext context, SignatureType sig, ClassType at, Stream.Builder<SignatureType> result) {
        List<ClassType> params = sig.parameterTypes();
        if (params.isEmpty()) {
            context.error("methodhandles.asvarargscollector.parameter.count");
            return false;
        }
        if (at.type().getKind() != TypeKind.ARRAY) {
            context.error("methodhandles.asvarargscollector.array");
            return false;
        }
        if (!context.typeFactory().types.isAssignable(at.type(), params.getLast().type())) {
            context.error("methodhandles.asvarargscollector.type");
            return false;
        }
        params = new ArrayList<>(params);
        params.set(params.size() - 1, at);
        result.add(new SignatureType(params, sig.returnType(), true));
        return true;
    }
}
