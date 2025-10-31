package org.checkerframework.checker.handles.behavior;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

public record AsVarargsCollectorNode(SignatureNode signatureNode, ClassNode arrayType) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        List<SignatureType> signature = signatureNode().evaluate(context).toList();
        List<ClassType> arrayType = arrayType().evaluate(context).toList();
        Stream.Builder<SignatureType> result = Stream.builder();
        for (SignatureType sig : signature) {
            for (ClassType at : arrayType) {
                List<ClassType> params = sig.parameterTypes();
                if (params.isEmpty()) {
                    context.error("methodhandles.asvarargscollector.parameter.count");
                    return Stream.empty();
                }
                if (!context.typeFactory().types.isAssignable(at.type(), params.getLast().type())) {
                    context.error("methodhandles.asvarargscollector.type");
                    return Stream.empty();
                }
                params = new ArrayList<>(params);
                params.set(params.size() - 1, at);
                result.add(new SignatureType(params, sig.returnType(), true));
            }
        }
        return result.build();
    }
}
