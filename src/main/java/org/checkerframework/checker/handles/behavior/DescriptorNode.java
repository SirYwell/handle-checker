package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.DescriptorType;
import org.checkerframework.checker.handles.type.LayoutType;

public interface DescriptorNode extends BehaviorNode<DescriptorType> {

    @Override
    default void apply(EvaluationContext context) {
        replaceDescriptor(context, evaluate(context));
    }
}
