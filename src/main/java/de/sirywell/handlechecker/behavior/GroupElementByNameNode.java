package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.PathElementType;
import de.sirywell.handlechecker.type.StringType;
import de.sirywell.handlechecker.util.CollectionSupport;

import java.util.List;

public record GroupElementByNameNode(BehaviorNode<StringType> name) implements BehaviorNode<PathElementType> {
    @Override
    public EvaluationResult<PathElementType> evaluate(EvaluationContext context) {
        EvaluationResult<StringType> nameResult = name().evaluate(context);
        if (nameResult instanceof IllegalResult<StringType>) {
            return IllegalResult.PATH_ELEMENT;
        }
        if (nameResult instanceof UnknownResult<StringType>) {
            return IllegalResult.PATH_ELEMENT;
        }
        List<StringType> name = nameResult.toList();
        return NormalResult.pathElement(
            CollectionSupport.mapToStream(name, PathElementType.NameGroupElementType::new)
        );
    }
}
