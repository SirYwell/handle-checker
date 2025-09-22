package org.checkerframework.checker.handles.behavior;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;

import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

public record MethodTypeNode(List<ClassNode> arguments) implements BehaviorNode<SignatureType> {
    @Override
    public void apply(final EvaluationContext context) {
        replaceSignature(context, evaluate(context));
    }

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final TypeMirror voidType = context.processingEnv().getTypeUtils().getNoType(TypeKind.VOID);
        final SignatureType baseSignature = new SignatureType(List.of(), new ClassType(voidType));
        final ClassNode retType = arguments().getFirst();
        final Stream<SignatureType> stream =
            new ChangeReturnTypeNode(new SignatureNode(List.of(baseSignature)), retType).evaluate(context);
        final List<ClassNode> tail = arguments().subList(1, arguments().size());
        return new AppendParameterTypesNode(new SignatureNode(stream.toList()), tail).evaluate(context);
    }
}
