package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.SignatureType;

import javax.lang.model.type.TypeKind;
import java.util.List;
import java.util.stream.Stream;

public record FindConstructorNode(
    BehaviorNode<ClassType> owner,
    BehaviorNode<SignatureType> methodType
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<ClassType> ownerResult = owner().evaluate(context);
        EvaluationResult<SignatureType> methodTypeResult = methodType().evaluate(context);
        if (EvaluationResult.anyIllegal(ownerResult, methodTypeResult)) {
            return IllegalResult.SIGNATURE;
        }
        if (ownerResult instanceof UnknownResult<ClassType>) {
            context.error("methodhandles.findctor.reftype");
            return IllegalResult.SIGNATURE;
        }
        if (methodTypeResult instanceof UnknownResult<SignatureType>) {
            context.error("methodhandles.findctor.return.type.void");
            return IllegalResult.SIGNATURE;
        }
        List<ClassType> owners = ownerResult.toList();
        List<SignatureType> methodTypes = methodTypeResult.toList();
        Stream.Builder<SignatureType> result = Stream.builder();
        for (final SignatureType type : methodTypes) {
            if (type.returnType().type().getKind() != TypeKind.VOID) {
                context.error("methodhandles.findctor.return.type.void");
                return IllegalResult.SIGNATURE;
            }
            for (ClassType classType : owners) {
                if (classType.type().getKind() == TypeKind.VOID || classType.type().getKind().isPrimitive()) {
                    context.error("methodhandles.findctor.reftype");
                    return IllegalResult.SIGNATURE;
                }
                result.add(new SignatureType(type.parameterTypes(), classType));
            }
        }
        // TODO recognize varargs methods
        return NormalResult.signature(result.build());
    }
}
