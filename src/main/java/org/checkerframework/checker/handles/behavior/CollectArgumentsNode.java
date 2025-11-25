package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.SignatureType;

import java.util.stream.Stream;

public record CollectArgumentsNode(SignatureNode target, IntNode pos, SignatureNode filter)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        return CollectCoordinatesNode.collect(
            SignatureType::parameterTypes,
            (st, l) -> new SignatureType(l, st.returnType()),
            target(),
            pos(),
            filter(),
            context
        );
    }
}
