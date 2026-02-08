package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.LongType;
import de.sirywell.handlechecker.type.PathElementType;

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
