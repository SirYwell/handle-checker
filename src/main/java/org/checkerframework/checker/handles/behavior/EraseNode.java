package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;

import javax.lang.model.type.TypeKind;

import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.javacutil.TypesUtils;

public record EraseNode(SignatureNode receiver) implements BehaviorNode<SignatureType> {

    @Override
    public void apply(final EvaluationContext context) {
        final Stream<SignatureType> stream = evaluate(context);
        replaceSignature(context, stream);
    }

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        return receiver().evaluate(context)
            .map(sig -> erase(sig, context));
    }

    private SignatureType erase(final SignatureType sig, final EvaluationContext context) {
        return new SignatureType(erase(sig.parameterTypes(), context), erase(sig.returnType(), context));
    }

    private List<ClassType> erase(final List<ClassType> classes, final EvaluationContext context) {
        return classes.stream().map(clazz -> erase(clazz, context)).toList();
    }

    private ClassType erase(final ClassType clazz, final EvaluationContext context) {
        if (clazz.type().getKind().isPrimitive() || clazz.type().getKind() == TypeKind.VOID) {
            return clazz;
        }
        return new ClassType(TypesUtils.getObjectTypeMirror(context.processingEnv()));
    }
}
