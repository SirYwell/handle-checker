package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.SignatureType;

import java.util.List;
import java.util.stream.Stream;

public record DropArgumentsNode(SignatureNode target, IntNode pos, List<ClassNode> argTypes) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        return new InsertParameterTypesNode(target(), pos(), argTypes()).evaluate(context);
    }
}
