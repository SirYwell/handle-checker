package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import javax.lang.model.util.Types;
import java.util.List;

public record ConstantNode(BehaviorNode<ClassType> type, ClassType staticObjectType) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(EvaluationContext context) {
        final Types types = context.processingEnv().getTypeUtils();
        EvaluationResult<ClassType> typeResult = type().evaluate(context);
        if (typeResult instanceof IllegalResult<ClassType>) {
            return IllegalResult.SIGNATURE;
        }
        if (typeResult instanceof UnknownResult<ClassType>) {
            // no proof for compatibility
            context.error("methodhandles.constant.incompatible");
            return IllegalResult.SIGNATURE;
        }
        List<ClassType> type = typeResult.toList();
        if (CollectionSupport.any(type,
                ct -> !types.isAssignable(staticObjectType().type(), ct.type()))) {
            context.error("methodhandles.constant.incompatible");
            return IllegalResult.SIGNATURE;
        }
        return NormalResult.signature(CollectionSupport.mapToStream(type, ct -> new SignatureType(List.of(), ct)));
    }
}
