package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.LayoutType;
import de.sirywell.handlechecker.type.StringType;
import de.sirywell.handlechecker.util.CollectionSupport;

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
