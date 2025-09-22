package org.checkerframework.checker.handles.behavior;

import java.util.List;

import org.checkerframework.checker.handles.type.ClassType;

public record ClassNode(List<ClassType> types) implements BehaviorNode {
    @Override
    public void evaluate(final EvaluationContext context) {

    }
}
