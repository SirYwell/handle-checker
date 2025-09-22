package org.checkerframework.checker.handles.behavior;

import java.util.List;

import org.checkerframework.checker.handles.type.SignatureType;

public record SignatureNode(List<SignatureType> signatures) implements BehaviorNode {
    @Override
    public void evaluate(final EvaluationContext context) {

    }
}
