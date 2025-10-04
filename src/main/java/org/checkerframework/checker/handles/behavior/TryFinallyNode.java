package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Types;

import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

public record TryFinallyNode(SignatureNode target, SignatureNode cleanup)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final Types types = context.processingEnv().getTypeUtils();
        final SignatureType[] target = target().evaluate(context).toArray(SignatureType[]::new);
        final SignatureType[] cleanup = cleanup().evaluate(context).toArray(SignatureType[]::new);
        final TypeMirror throwable = context.getTypeByName("java.lang.Throwable");
        for (final SignatureType targetType : target) {
            final boolean isVoid = targetType.returnType().type().getKind() == TypeKind.VOID;
            for (final SignatureType cleanupType : cleanup) {
                if (!types.isSameType(targetType.returnType().type(), cleanupType.returnType().type())) {
                    context.error("methodhandles.guardwithtest.return.mismatch");
                    return Stream.empty();
                }
                if (cleanupType.parameterTypes().isEmpty() ||
                    !types.isSameType(throwable, cleanupType.parameterTypes().getFirst().type())) {
                    context.error("methodhandles.tryfinally.leading.throwable.parameter");
                    return Stream.empty();
                }
                if (!isVoid && (cleanupType.parameterTypes().size() < 2 ||
                    !types.isSameType(cleanupType.parameterTypes().get(1).type(), targetType.returnType().type()))) {
                    context.error("methodhandles.tryfinally.leading.result.parameter");
                    return Stream.empty();
                }
                List<ClassType> sublist =
                    cleanupType.parameterTypes().subList(isVoid ? 1 : 2, cleanupType.parameterTypes().size());
                if (!NodeSupport.effectivelyIdentical(sublist, targetType.parameterTypes(), types)) {
                    context.error("methodhandles.tryfinally.parameters.mismatch");
                    return Stream.empty();
                }
            }
        }
        return Stream.of(target);
    }
}
