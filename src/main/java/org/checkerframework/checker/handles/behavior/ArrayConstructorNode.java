package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.javacutil.TypesUtils;

import javax.lang.model.type.TypeKind;
import java.util.List;
import java.util.stream.Stream;

public record ArrayConstructorNode(ClassNode classNode) implements BehaviorNode<SignatureType> {
    @Override
    public void apply(EvaluationContext context) {
        final Stream<SignatureType> stream = evaluate(context);
        replaceSignature(context, stream);
    }

    @Override
    public Stream<SignatureType> evaluate(EvaluationContext context) {
        if (classNode().evaluate(context)
                .anyMatch(ct -> ct.type().getKind() != TypeKind.ARRAY)) {
            context.checker().reportError(context.tree(), "methodhandles.arraytype");
            return Stream.empty();
        }
        ClassType intType = new ClassType(context.processingEnv().getTypeUtils().getPrimitiveType(TypeKind.INT));
        List<ClassType> parameters = List.of(intType);
        return classNode().evaluate(context).map(ct -> new SignatureType(parameters, ct));
    }
}
