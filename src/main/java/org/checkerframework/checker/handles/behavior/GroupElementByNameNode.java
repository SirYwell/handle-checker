package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.PathElementType;
import org.checkerframework.checker.handles.type.StringType;
import org.checkerframework.checker.handles.util.CollectionSupport;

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
