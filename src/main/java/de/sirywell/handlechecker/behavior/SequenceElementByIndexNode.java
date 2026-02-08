package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.LongType;
import de.sirywell.handlechecker.type.PathElementType;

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
