package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;
import java.util.List;
import java.util.stream.Stream;

public record TryFinallyNode(SignatureNode target, SignatureNode cleanup) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final List<SignatureType> target = target().evaluate(context).toList();
        final List<SignatureType> cleanup = cleanup().evaluate(context).toList();
        if (context.failIfAnyUnknown(target, cleanup)) {
            return Stream.empty();
        }
        final Types types = context.processingEnv().getTypeUtils();
        final ClassType throwable = context.getTypeByName("java.lang.Throwable");
        for (final SignatureType targetType : target) {
            final boolean isVoid = targetType.returnType().type().getKind() == TypeKind.VOID;
            for (final SignatureType cleanupType : cleanup) {
                if (!targetType.returnType().isSameType(cleanupType.returnType(), types)) {
                    context.error("methodhandles.guardwithtest.return.mismatch");
                    return Stream.empty();
                }
                if (cleanupType.parameterTypes().isEmpty() ||
                    !throwable.isSameType(cleanupType.parameterTypes().getFirst(), types)) {
                    context.error("methodhandles.tryfinally.leading.throwable.parameter");
                    return Stream.empty();
                }
                if (!isVoid && (cleanupType.parameterTypes().size() < 2 ||
                    !cleanupType.parameterTypes().get(1).isSameType(targetType.returnType(), types))) {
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
        return target.stream();
    }
}
