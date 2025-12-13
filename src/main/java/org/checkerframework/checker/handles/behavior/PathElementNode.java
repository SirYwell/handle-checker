package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.DescriptorType;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.PathElementType;

public interface PathElementNode extends BehaviorNode<PathElementType> {

    @Override
    default void apply(EvaluationContext context) {
        replacePathElement(context, evaluate(context));
    }
}
