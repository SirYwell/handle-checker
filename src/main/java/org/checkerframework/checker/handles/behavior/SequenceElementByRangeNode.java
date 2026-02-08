package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LongType;
import org.checkerframework.checker.handles.type.PathElementType;

import java.util.List;
import java.util.stream.Stream;

public record SequenceElementByRangeNode(
    BehaviorNode<LongType> start,
    BehaviorNode<LongType> step
) implements BehaviorNode<PathElementType> {
    @Override
    public EvaluationResult<PathElementType> evaluate(EvaluationContext context) {
        EvaluationResult<LongType> strt = start().evaluate(context);
        EvaluationResult<LongType> stp = step().evaluate(context);
        if (EvaluationResult.anyIllegal(strt, stp)) {
            return IllegalResult.PATH_ELEMENT;
        }
        if (strt instanceof UnknownResult<LongType>) {
            context.error("pathelement.sequence.byrange.outofbounds");
            return IllegalResult.PATH_ELEMENT;
        }
        if (stp instanceof UnknownResult<LongType>) {
            context.error("pathelement.sequence.byrange.zerostep");
            return IllegalResult.PATH_ELEMENT;
        }
        // toList is safe now
        List<LongType> start = strt.toList();
        List<LongType> step = stp.toList();
        Stream.Builder<PathElementType> result = Stream.builder();
        for (LongType sta : start) {
            for (LongType ste : step) {
                if (sta.value() < 0) {
                    context.error("pathelement.sequence.byrange.outofbounds");
                    return IllegalResult.PATH_ELEMENT;
                }
                if (ste.value() == 0) {
                    context.error("pathelement.sequence.byrange.zerostep");
                    return IllegalResult.PATH_ELEMENT;
                }
                result.add(new PathElementType.RangeSequenceElementType(sta, ste));
            }
        }
        return NormalResult.pathElement(result.build());
    }
}
