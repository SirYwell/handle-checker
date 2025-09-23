package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;

import javax.lang.model.element.TypeElement;
import javax.lang.model.type.PrimitiveType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;

import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.javacutil.TypesUtils;

public record UnwrapNode(SignatureNode receiver) implements BehaviorNode<SignatureType> {
    @Override
    public void apply(final EvaluationContext context) {
        final Stream<SignatureType> stream = evaluate(context);
        replaceSignature(context, stream);
    }

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        return receiver().evaluate(context)
            .map(sig -> unwrap(sig, context));
    }

    private SignatureType unwrap(final SignatureType sig, final EvaluationContext context) {
        return new SignatureType(unwrap(sig.parameterTypes(), context), unwrap(sig.returnType(), context, true));
    }

    private List<ClassType> unwrap(final List<ClassType> classes, final EvaluationContext context) {
        return classes.stream().map(pt -> unwrap(pt, context, false)).toList();
    }

    private ClassType unwrap(final ClassType clazz, final EvaluationContext context, boolean atReturn) {
        final Types typeUtils = context.processingEnv().getTypeUtils();
        if (TypesUtils.isBoxedPrimitive(clazz.type())) {
            return new ClassType(typeUtils.unboxedType(clazz.type()));
        }
        final TypeElement voidType = context.processingEnv().getElementUtils().getTypeElement("java.lang.Void");
        if (atReturn && typeUtils.isSameType(voidType.asType(), clazz.type())) {
            return new ClassType(context.processingEnv().getTypeUtils().getNoType(TypeKind.VOID));
        }
        return clazz;
    }
}
