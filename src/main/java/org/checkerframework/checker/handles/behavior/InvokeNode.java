package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

public record InvokeNode(SignatureNode receiver, List<ClassType> staticArgumentTypes, ClassType staticReturnType)
    implements BehaviorNode<ClassType> {
    @Override
    public void apply(final EvaluationContext context) {
        evaluate(context);
    }

    @Override
    public Stream<ClassType> evaluate(final EvaluationContext context) {
        final AsTypeNode asTypeNode = new AsTypeNode(receiver,
            new DirectSignatureNode(List.of(new SignatureType(staticArgumentTypes(), staticReturnType()))));
        return new InvokeExactNode(asTypeNode, staticArgumentTypes(), staticReturnType(), false, false).evaluate(context);
    }
}
