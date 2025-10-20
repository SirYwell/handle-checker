package org.checkerframework.checker.handles.behavior;

import java.util.stream.Stream;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.SignatureType;

public record WhileLoopNode(SignatureNode init, SignatureNode body, SignatureNode pred)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        // the typing rules are the same, reuse!
        return new DoWhileLoopNode(init(), body(), pred()).evaluate(context);
    }
}
