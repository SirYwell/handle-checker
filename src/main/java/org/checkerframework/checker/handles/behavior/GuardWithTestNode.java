package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.SignatureType;

import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;
import java.util.List;
import java.util.stream.Stream;

public record GuardWithTestNode(
    BehaviorNode<SignatureType> test,
    BehaviorNode<SignatureType> target,
    BehaviorNode<SignatureType> fallback
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<SignatureType> testResult = test().evaluate(context);
        EvaluationResult<SignatureType> targetResult = target().evaluate(context);
        EvaluationResult<SignatureType> fallbackResult = fallback().evaluate(context);
        if (EvaluationResult.anyIllegal(testResult, targetResult, fallbackResult)) {
            return IllegalResult.SIGNATURE;
        }
        if (EvaluationResult.anyUnknown(testResult, targetResult, fallbackResult)) {
            context.error("methodhandles.guardwithtest.parameters.mismatch");
            return IllegalResult.SIGNATURE;
        }
        List<SignatureType> test = testResult.toList();
        List<SignatureType> target = targetResult.toList();
        List<SignatureType> fallback = fallbackResult.toList();
        Types types = context.processingEnv().getTypeUtils();
        Stream.Builder<SignatureType> result = Stream.builder();
        for (final SignatureType t : test) {
            if (t.returnType().type().getKind() != TypeKind.BOOLEAN) {
                context.error("methodhandles.guardwithtest.test.return.type");
                return IllegalResult.SIGNATURE;
            }
        }
        for (final SignatureType targetType : target) {
            for (final SignatureType fallbackType : fallback) {
                if (!NodeSupport.identical(targetType.parameterTypes(), fallbackType.parameterTypes(), types)) {
                    context.error("methodhandles.guardwithtest.parameters.mismatch");
                    return IllegalResult.SIGNATURE;
                }
                if (!targetType.returnType().isSameType(fallbackType.returnType(), types)) {
                    context.error("methodhandles.guardwithtest.return.mismatch");
                    return IllegalResult.SIGNATURE;
                }
                for (final SignatureType t : test) {
                    if (!NodeSupport.effectivelyIdentical(t.parameterTypes(), targetType.parameterTypes(), types)) {
                        context.error("methodhandles.guardwithtest.parameters.test.mismtach");
                        return IllegalResult.SIGNATURE;
                    }
                }
                result.add(targetType);
            }
        }
        return NormalResult.signature(result.build());
    }
}
