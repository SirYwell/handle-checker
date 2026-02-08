package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import javax.lang.model.type.TypeKind;
import java.util.ArrayList;
import java.util.List;

public record IdentityNode(BehaviorNode<ClassType> type) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<ClassType> typeResult = type().evaluate(context);
        if (typeResult instanceof IllegalResult<ClassType>) {
            return IllegalResult.SIGNATURE;
        }
        if (typeResult instanceof UnknownResult<ClassType>) {
            context.error("methodhandles.identity.void");
            return IllegalResult.SIGNATURE;
        }
        List<SignatureType> result = new ArrayList<>();
        List<ClassType> classTypes = typeResult.toList();
        for (ClassType type : classTypes) {
            if (type.type().getKind() == TypeKind.VOID) {
                context.error("methodhandles.identity.void");
                return IllegalResult.SIGNATURE;
            }
            result.add(new SignatureType(List.of(type), type));
        }
        return NormalResult.signature(result.stream());
    }

}
