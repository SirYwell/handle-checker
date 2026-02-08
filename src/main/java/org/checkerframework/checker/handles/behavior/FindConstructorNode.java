package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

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
