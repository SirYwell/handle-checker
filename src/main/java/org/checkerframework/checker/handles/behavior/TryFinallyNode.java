package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;
import java.util.List;

public record TryFinallyNode(
    BehaviorNode<SignatureType> target,
    BehaviorNode<SignatureType> cleanup
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<SignatureType> targetResult = target().evaluate(context);
        EvaluationResult<SignatureType> cleanupResult = cleanup().evaluate(context);
        if (EvaluationResult.anyIllegal(targetResult, cleanupResult)) {
            return IllegalResult.SIGNATURE;
        }
        if (EvaluationResult.anyUnknown(targetResult, cleanupResult)) {
            context.error("methodhandles.tryfinally.return.mismatch");
            return IllegalResult.SIGNATURE;
        }
        final List<SignatureType> target = targetResult.toList();
        final List<SignatureType> cleanup = cleanupResult.toList();
        final Types types = context.processingEnv().getTypeUtils();
        final ClassType throwable = context.getTypeByName("java.lang.Throwable");
        for (final SignatureType targetType : target) {
            final boolean isVoid = targetType.returnType().type().getKind() == TypeKind.VOID;
            for (final SignatureType cleanupType : cleanup) {
                if (!targetType.returnType().isSameType(cleanupType.returnType(), types)) {
                    context.error("methodhandles.tryfinally.return.mismatch");
                    return IllegalResult.SIGNATURE;
                }
                if (cleanupType.parameterTypes().isEmpty() ||
                    !throwable.isSameType(cleanupType.parameterTypes().getFirst(), types)) {
                    context.error("methodhandles.tryfinally.leading.throwable.parameter");
                    return IllegalResult.SIGNATURE;
                }
                if (!isVoid && (cleanupType.parameterTypes().size() < 2 ||
                    !cleanupType.parameterTypes().get(1).isSameType(targetType.returnType(), types))) {
                    context.error("methodhandles.tryfinally.leading.result.parameter");
                    return IllegalResult.SIGNATURE;
                }
                List<ClassType> sublist =
                    cleanupType.parameterTypes().subList(isVoid ? 1 : 2, cleanupType.parameterTypes().size());
                if (!NodeSupport.effectivelyIdentical(sublist, targetType.parameterTypes(), types)) {
                    context.error("methodhandles.tryfinally.parameters.mismatch");
                    return IllegalResult.SIGNATURE;
                }
            }
        }
        return NormalResult.signature(target.stream());
    }
}
