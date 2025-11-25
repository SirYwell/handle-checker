package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.HandleAnnotatedTypeFactory;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.SignatureType;

public record MethodTypeNode(List<ClassNode> arguments) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final SignatureType baseSignature = context.baseSignature();
        final ClassNode retType = arguments().getFirst();
        final Stream<SignatureType> stream =
            new ChangeReturnTypeNode(new DirectSignatureNode(List.of(baseSignature)), retType).evaluate(context);
        final List<ClassNode> tail = arguments().subList(1, arguments().size());
        return new AppendParameterTypesNode(new DirectSignatureNode(stream.toList()), tail).evaluate(context);
    }
}
