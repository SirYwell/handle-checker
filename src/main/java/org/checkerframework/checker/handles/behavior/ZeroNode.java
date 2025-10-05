package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;
import javax.lang.model.util.Types;

import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

public record ZeroNode(ClassNode classNode) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(EvaluationContext context) {
        return classNode().evaluate(context).map(ct -> new SignatureType(List.of(), ct));
    }
}
