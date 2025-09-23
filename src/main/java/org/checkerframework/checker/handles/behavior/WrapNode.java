package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.PrimitiveType;
import javax.lang.model.type.TypeKind;

import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

public record WrapNode(SignatureNode receiver) implements BehaviorNode<SignatureType> {
    @Override
    public void apply(final EvaluationContext context) {
        final Stream<SignatureType> stream = evaluate(context);
        replaceSignature(context, stream);
    }

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        return receiver().evaluate(context)
            .map(sig -> wrap(sig, context));
    }

    private SignatureType wrap(final SignatureType sig, final EvaluationContext context) {
        return new SignatureType(wrap(sig.parameterTypes(), context), wrap(sig.returnType(), context));
    }

    private List<ClassType> wrap(final List<ClassType> classes, final EvaluationContext context) {
        return classes.stream().map(pt -> wrap(pt, context)).toList();
    }

    private ClassType wrap(final ClassType clazz, final EvaluationContext context) {
        if (clazz.type() instanceof PrimitiveType pt) {
            return new ClassType(context.processingEnv().getTypeUtils().boxedClass(pt).asType());
        }
        if (clazz.type().getKind() == TypeKind.VOID) {
            final TypeElement voidType = context.processingEnv().getElementUtils().getTypeElement("java.lang.Void");
            return new ClassType(context.processingEnv().getTypeUtils().getDeclaredType(voidType));
        }
        return clazz;
    }
}
