package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import java.util.List;

public record ZeroNode(BehaviorNode<ClassType> classNode) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(EvaluationContext context) {
        EvaluationResult<ClassType> result = classNode().evaluate(context);
        return switch (result) {
            case IllegalResult<ClassType> _ -> IllegalResult.SIGNATURE;
            case NormalResult<ClassType>(_, var values) ->
                NormalResult.signature(values.map(ct -> new SignatureType(List.of(), ct)));
            case UnknownResult<ClassType> _ -> UnknownResult.SIGNATURE;
        };
    }
}
