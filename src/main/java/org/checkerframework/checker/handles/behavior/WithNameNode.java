package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.StringType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import java.util.List;

public record WithNameNode(
    BehaviorNode<LayoutType> receiver,
    BehaviorNode<StringType> name
) implements BehaviorNode<LayoutType> {
    @Override
    public EvaluationResult<LayoutType> evaluate(EvaluationContext context) {
        EvaluationResult<LayoutType> r = receiver().evaluate(context);
        EvaluationResult<StringType> n = name().evaluate(context);
        if (r instanceof IllegalResult<LayoutType> || n instanceof IllegalResult<StringType>) {
            return IllegalResult.LAYOUT;
        }
        if (r instanceof UnknownResult<LayoutType> || n instanceof UnknownResult<StringType>) {
            // all layouts can have any names
            return UnknownResult.LAYOUT;
        }
        List<LayoutType> receiver = r.toList();
        List<StringType> name = n.toList();
        return NormalResult.layout(CollectionSupport.crossProduct(receiver, name, LayoutType::withName));
    }
}
