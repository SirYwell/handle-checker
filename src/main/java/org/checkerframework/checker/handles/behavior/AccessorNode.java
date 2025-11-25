package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.HandleAnnotatedTypeFactory;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;

public interface AccessorNode extends BehaviorNode<AccessorType> {

    @Override
    default void apply(EvaluationContext context) {
        replaceAccessor(context, evaluate(context));
    }
}
