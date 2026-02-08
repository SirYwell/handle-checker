package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.PathElementType;
import org.checkerframework.checker.handles.util.CollectionSupport;
import org.checkerframework.checker.handles.util.LList;
import org.checkerframework.checker.handles.util.Path;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public record SelectNode(
    BehaviorNode<LayoutType> receiver,
    List<BehaviorNode<PathElementType>> elements
) implements BehaviorNode<LayoutType> {

    @Override
    public EvaluationResult<LayoutType> evaluate(EvaluationContext context) {
        EvaluationResult<LayoutType> receiverResult = receiver().evaluate(context);
        List<EvaluationResult<PathElementType>> elementsResults = CollectionSupport.map(
            elements(),
            pen -> pen.evaluate(context)
        );
        if (EvaluationResult.anyIllegal(receiverResult) || EvaluationResult.anyIllegal(elementsResults)) {
            return IllegalResult.LAYOUT;
        }
        if (EvaluationResult.anyUnknown(receiverResult) || EvaluationResult.anyUnknown(elementsResults)) {
            context.error("layout.path.selecting.unknown");
            return IllegalResult.LAYOUT;
        }
        List<LayoutType> receiver = receiverResult.toList();
        LList<List<PathElementType>> elements = LList.of(
            CollectionSupport.map(elementsResults, EvaluationResult::toList)
        );
        Stream.Builder<LayoutType> result = Stream.builder();
        for (LayoutType r : receiver) {
            List<Path> paths = new ArrayList<>();
            if (!Path.apply(r, elements, paths::add, context)) {
                return IllegalResult.LAYOUT;
            }
            if (paths.stream().anyMatch(Path::hasDereference)) {
                context.error("layout.path.selecting.dereference");
                return IllegalResult.LAYOUT;
            }
            boolean hasSequenceWithIndexPathElement = paths.stream().anyMatch(
                path -> path.taken().stream()
                    .anyMatch(
                        pet -> pet instanceof PathElementType.IndexSequenceElementType
                            || pet instanceof PathElementType.RangeSequenceElementType)
            );
            if (hasSequenceWithIndexPathElement) {
                context.error("layout.path.selecting.sequence.index");
                return IllegalResult.LAYOUT;
            }
            paths.forEach(p -> result.add(p.selected()));
        }
        return NormalResult.layout(result.build());
    }
}
