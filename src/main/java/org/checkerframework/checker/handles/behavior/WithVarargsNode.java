package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.BooleanType;
import org.checkerframework.checker.handles.type.SignatureType;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public record WithVarargsNode(SignatureNode signatureNode, BooleanNode makeVarargs) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        List<SignatureType> signature = signatureNode().evaluate(context).toList();
        List<BooleanType> makeVarargs = makeVarargs().evaluate(context).toList();
        if (context.failIfAnyUnknown(signature, makeVarargs)) {
            return Stream.empty();
        }
        Stream.Builder<SignatureType> result = Stream.builder();
        for (BooleanType make : makeVarargs) {
            for (SignatureType sig : signature) {
                if (make.value() == sig.variadic()) {
                    result.add(sig);
                } else if (make.value()) {
                    if (sig.parameterTypes().isEmpty()) {
                        context.error("methodhandles.withvarargs.noarg");
                        return Stream.empty();
                    }
                    if (!AsVarargsCollectorNode.asVarargsCollector(context, sig, sig.parameterTypes().getLast(), result)) {
                        return Stream.empty();
                    }
                } else {
                    result.add(new SignatureType(new ArrayList<>(sig.parameterTypes()), sig.returnType()));
                }
            }
        }
        return result.build();
    }
}
