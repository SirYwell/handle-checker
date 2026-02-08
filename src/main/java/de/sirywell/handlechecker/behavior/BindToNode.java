package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.SignatureType;
import org.checkerframework.javacutil.TypesUtils;

import java.util.List;
import java.util.stream.Stream;

public record BindToNode(
    BehaviorNode<SignatureType> receiver,
    ClassType staticBindToType
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<SignatureType> receiverResult = receiver().evaluate(context);
        if (receiverResult instanceof IllegalResult<SignatureType>) {
            return IllegalResult.SIGNATURE;
        }
        if (receiverResult instanceof UnknownResult<SignatureType>) {
            context.error("methodhandles.bindto.incompatible");
            return IllegalResult.SIGNATURE;
        }
        List<SignatureType> receiver = receiverResult.toList();
        Stream.Builder<SignatureType> result = Stream.builder();
        for (SignatureType signatureType : receiver) {
            if (!bindTo(signatureType, context, result)) {
                return IllegalResult.SIGNATURE;
            }
        }
        return NormalResult.signature(result.build());
    }

    private boolean bindTo(SignatureType signature, EvaluationContext context, Stream.Builder<SignatureType> result) {
        List<ClassType> parameterTypes = signature.parameterTypes();
        int size = parameterTypes.size();
        if (size == 0) {
            context.error("methodhandles.bindto.parameter.none");
            return false;
        }
        ClassType first = parameterTypes.getFirst();
        if (TypesUtils.isPrimitive(first.type())) {
            context.error("methodhandles.bindto.parameter.primitive");
            return false;
        }
        // This is stricter, e.g. "(Integer)void".bindTo((Object) 1) will not type check!
        // But if we pass this check, it is guaranteed to succeed at runtime.
        // Use isAssignable rather than isSubtype to properly deal with boxing.
        if (context.processingEnv().getTypeUtils().isAssignable(staticBindToType().type(), first.type())) {
            result.add(new SignatureType(parameterTypes.subList(1, size), signature.returnType()));
            return true;
        }
        context.error("methodhandles.bindto.incompatible");
        return false;
    }
}
