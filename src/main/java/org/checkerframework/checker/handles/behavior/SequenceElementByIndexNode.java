package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LongType;
import org.checkerframework.checker.handles.type.PathElementType;

import java.util.List;

public record SequenceElementByIndexNode(BehaviorNode<LongType> index) implements BehaviorNode<PathElementType> {
    @Override
    public EvaluationResult<PathElementType> evaluate(EvaluationContext context) {
        EvaluationResult<LongType> ir = index().evaluate(context);
        List<LongType> longs;
        switch (ir) {
            case IllegalResult<LongType> _ -> {
                return IllegalResult.PATH_ELEMENT;
            }
            case NormalResult<LongType>(_, var values) -> longs = values.toList();
            case UnknownResult<LongType> _ -> {
                context.error("pathelement.sequence.byindex.outofbounds");
                return IllegalResult.PATH_ELEMENT;
            }
        }
        for (LongType l : longs) {
            if (l.value() < 0) {
                context.error("pathelement.sequence.byindex.outofbounds");
                return IllegalResult.PATH_ELEMENT;
            }
        }
        return NormalResult.pathElement(longs.stream().map(PathElementType.IndexSequenceElementType::new));
    }
}
