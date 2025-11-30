package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LayoutType;

public interface LayoutNode extends BehaviorNode<LayoutType> {

    @Override
    default void apply(EvaluationContext context) {
        replaceLayout(context, evaluate(context));
    }
}
