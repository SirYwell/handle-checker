package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.SignatureType;

import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;
import java.util.List;
import java.util.stream.Stream;

public record GuardWithTestNode(SignatureNode test, SignatureNode target, SignatureNode fallback)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        List<SignatureType> test = test().evaluate(context).toList();
        List<SignatureType> target = target().evaluate(context).toList();
        List<SignatureType> fallback = fallback().evaluate(context).toList();
        if (context.failIfAnyUnknown(test, target, fallback)) {
            return Stream.empty();
        }
        Types types = context.processingEnv().getTypeUtils();
        Stream.Builder<SignatureType> result = Stream.builder();
        for (final SignatureType t : test) {
            if (t.returnType().type().getKind() != TypeKind.BOOLEAN) {
                context.error("methodhandles.guardwithtest.test.return.type");
                return Stream.empty();
            }
        }
        for (final SignatureType targetType : target) {
            for (final SignatureType fallbackType : fallback) {
                if (!NodeSupport.identical(targetType.parameterTypes(), fallbackType.parameterTypes(), types)) {
                    context.error("methodhandles.guardwithtest.parameters.mismatch");
                    return Stream.empty();
                }
                if (!targetType.returnType().isSameType(fallbackType.returnType(), types)) {
                    context.error("methodhandles.guardwithtest.return.mismatch");
                    return Stream.empty();
                }
                for (final SignatureType t : test) {
                    if (!NodeSupport.effectivelyIdentical(t.parameterTypes(), targetType.parameterTypes(), types)) {
                        context.error("methodhandles.guardwithtest.parameters.test.mismtach");
                        return Stream.empty();
                    }
                }
                result.add(targetType);
            }
        }
        return result.build();
    }
}
