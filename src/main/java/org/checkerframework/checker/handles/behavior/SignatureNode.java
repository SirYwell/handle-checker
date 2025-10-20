package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.SignatureType;


public interface SignatureNode extends BehaviorNode<SignatureType> {

    @Override
    default void apply(EvaluationContext context) {
        replaceSignature(context, evaluate(context));
    }
}
