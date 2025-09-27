package org.checkerframework.checker.handles.behavior;

import java.util.stream.Stream;

import org.checkerframework.checker.handles.type.SignatureType;


public interface SignatureNode extends BehaviorNode<SignatureType> {

    @Override
    default void apply(EvaluationContext context) {
        final Stream<SignatureType> stream = evaluate(context);
        replaceSignature(context, stream);
    }
}
