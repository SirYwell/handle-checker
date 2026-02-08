package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.SignatureType;

import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;
import java.util.List;
import java.util.stream.Stream;

public record InvokeExactNode(
    BehaviorNode<SignatureType> receiver,
    List<ClassType> staticArgumentTypes,
    ClassType staticReturnType,
    boolean warnIfEmptyReceiver,
    boolean nullToVoid
) implements BehaviorNode<ClassType> {
    @Override
    public void apply(final EvaluationContext context) {
        evaluate(context);
    }

    @Override
    public EvaluationResult<ClassType> evaluate(final EvaluationContext context) {
        EvaluationResult<SignatureType> receiverResult = receiver().evaluate(context);
        if (receiverResult instanceof IllegalResult<SignatureType>) {
            return IllegalResult.CLASS;
        }
        if (receiverResult instanceof UnknownResult<SignatureType>) {
            context.error("methodhandles.invokeexact.unknown.target");
            return IllegalResult.CLASS;
        }
        List<SignatureType> receiver = receiverResult.toList();
        if (receiver.isEmpty()) {
            if (warnIfEmptyReceiver()) {
                context.error("methodhandles.invokeexact.unknown.target");
            }
            return IllegalResult.CLASS;
        }
        final Types typeUtils = context.processingEnv().getTypeUtils();
        for (final SignatureType signature : receiver) {
            final List<ClassType> parameterTypes = signature.parameterTypes();
            final int size = parameterTypes.size();
            if (size != staticArgumentTypes().size()) {
                context.error("methodhandles.invokeexact.parameter.count", size, staticArgumentTypes().size());
                return IllegalResult.CLASS;
            }
            for (int i = 0; i < size; i++) {
                ClassType staticType = staticArgumentTypes().get(i);
                if (nullToVoid() && staticType.type().getKind() == TypeKind.NULL) {
                    staticType = context.getTypeByName("java.lang.Void");
                }
                if (!parameterTypes.get(i).isSameType(staticType, typeUtils)) {
                    context.error("methodhandles.invokeexact.parameter.type", i, parameterTypes.get(i), staticType);
                    return IllegalResult.CLASS;
                }
            }
            if (!signature.returnType().isSameType(staticReturnType(), typeUtils)) {
                context.error("methodhandles.invokeexact.return.type", signature.returnType(), staticReturnType());
                return IllegalResult.CLASS;
            }
        }
        return NormalResult.class_(Stream.of(staticReturnType()));
    }
}
