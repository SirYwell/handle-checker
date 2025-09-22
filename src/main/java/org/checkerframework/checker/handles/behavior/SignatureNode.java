package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.type.SignatureType;

public record SignatureNode(List<SignatureType> signatures) implements BehaviorNode<SignatureType> {
    @Override
    public void apply(final EvaluationContext context) {

    }

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        return signatures().stream();
    }
}
