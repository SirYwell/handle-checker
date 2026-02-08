package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.LayoutType;
import de.sirywell.handlechecker.util.CollectionSupport;

import java.util.List;

public record WithoutNameNode(BehaviorNode<LayoutType> receiver) implements BehaviorNode<LayoutType> {
    @Override
    public EvaluationResult<LayoutType> evaluate(EvaluationContext context) {
        EvaluationResult<LayoutType> receiverResult = receiver().evaluate(context);
        if (!(receiverResult instanceof NormalResult<LayoutType>)) {
            return receiverResult;
        }
        List<LayoutType> receiver = receiverResult.toList();
        return NormalResult.layout(CollectionSupport.mapToStream(receiver, l -> l.withName(null)).distinct());
    }
}
