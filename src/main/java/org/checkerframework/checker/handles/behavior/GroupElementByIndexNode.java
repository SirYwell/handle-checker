package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LongType;
import org.checkerframework.checker.handles.type.PathElementType;

import java.util.ArrayList;
import java.util.List;

public record GroupElementByIndexNode(BehaviorNode<LongType> index) implements BehaviorNode<PathElementType> {

    @Override
    public EvaluationResult<PathElementType> evaluate(EvaluationContext context) {
        EvaluationResult<LongType> indexResult = index().evaluate(context);
        if (indexResult instanceof IllegalResult<LongType>) {
            return IllegalResult.PATH_ELEMENT;
        }
        if (indexResult instanceof UnknownResult<LongType>) {
            // no proof of being non-negative
            context.error("layout.group.index.negative");
            return IllegalResult.PATH_ELEMENT;
        }
        List<PathElementType> result = new ArrayList<>();
        for (LongType index : indexResult.toList()) {
            if (index.value() < 0) {
                context.error("layout.group.index.negative");
                return IllegalResult.PATH_ELEMENT;
            }
            result.add(new PathElementType.IndexGroupElementType(index));
        }
        return NormalResult.pathElement(result.stream());
    }
}
