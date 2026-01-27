package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.SignatureType;

import java.util.List;
import java.util.stream.Stream;

public record ZeroNode(ClassNode classNode) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(EvaluationContext context) {
        if (context.failIfAnyEmpty(classNode().types())) {
            return Stream.empty();
        }
        return classNode().evaluate(context).map(ct -> new SignatureType(List.of(), ct));
    }
}
