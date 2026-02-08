package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.LongType;
import de.sirywell.handlechecker.type.PathElementType;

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
