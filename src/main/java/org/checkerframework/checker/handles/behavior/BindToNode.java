package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.qual.UnknownSignature;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.javacutil.AnnotationBuilder;
import org.checkerframework.javacutil.TypesUtils;

public record BindToNode(SignatureNode signatureNode, ClassType staticBindToType) implements BehaviorNode<SignatureType> {
    @Override
    public void apply(final EvaluationContext context) {
        final String[] list = evaluate(context)
            .map(SignatureType::toString)
            .toArray(String[]::new);
        if (list.length != signatureNode().signatures().size()) {
            context.annotations().replaceAnnotation(AnnotationBuilder.fromClass(context.processingEnv()
                .getElementUtils(), UnknownSignature.class));
        } else {
            replaceSignature(context, list);
        }
    }

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        return signatureNode().signatures().stream()
            .flatMap(signature -> bindTo(signature, context));
    }

    private Stream<SignatureType> bindTo(final SignatureType signature, final EvaluationContext context) {
        final List<ClassType> parameterTypes = signature.parameterTypes();
        final int size = parameterTypes.size();
        if (size == 0) {
            return Stream.empty();
        }
        final ClassType first = parameterTypes.getFirst();
        if (TypesUtils.isPrimitive(first.type())) {
            return Stream.empty();
        }
        // This is stricter, e.g. "(Integer)void".bindTo((Object) 1) will not type check!
        // But if we pass this check, it is guaranteed to succeed at runtime.
        // Use isAssignable rather than isSubtype to properly deal with boxing.
        if (context.processingEnv().getTypeUtils().isAssignable(staticBindToType().type(), first.type())) {
            return Stream.of(new SignatureType(parameterTypes.subList(1, size), signature.returnType()));
        }
        return Stream.empty();
    }
}
