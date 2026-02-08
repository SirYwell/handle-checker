package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import java.util.List;

public record MethodTypeNode(List<BehaviorNode<ClassType>> arguments) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        SignatureType baseSignature = context.baseSignature();
        BehaviorNode<ClassType> retType = arguments().getFirst();
        EvaluationResult<SignatureType> changeResult = new ChangeReturnTypeNode(
            new NormalNode<>(SignatureType.class, List.of(baseSignature)), retType
        ).evaluate(context);
        if (!(changeResult instanceof NormalResult<SignatureType>)) {
            return changeResult;
        }
        List<BehaviorNode<ClassType>> tail = arguments().subList(1, arguments().size());
        return new AppendParameterTypesNode(new NormalNode<>(SignatureType.class, changeResult.toList()), tail)
            .evaluate(context);
    }
}
