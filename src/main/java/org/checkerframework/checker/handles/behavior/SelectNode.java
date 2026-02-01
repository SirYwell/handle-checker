package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.PathElementType;
import org.checkerframework.checker.handles.util.LList;
import org.checkerframework.checker.handles.util.Path;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

public record SelectNode(LayoutNode receiver, List<PathElementNode> elements) implements LayoutNode {

    @Override
    public Stream<LayoutType> evaluate(EvaluationContext context) {
        List<LayoutType> receiver = receiver().evaluate(context).toList();
        List<List<PathElementType>> list = elements().stream()
            .map(pen -> pen.evaluate(context).toList())
            .toList();
        if (context.failIfAnyUnknown(receiver) || context.failIfAnyUnknown(list.toArray(Collection[]::new))) {
            return Stream.empty();
        }
        LList<List<PathElementType>> elements = LList.of(list);
        Stream.Builder<LayoutType> result = Stream.builder();
        for (LayoutType r : receiver) {
            List<Path> paths = new ArrayList<>();
            if (!Path.apply(r, elements, paths::add, context)) {
                return Stream.empty();
            }
            if (paths.stream().anyMatch(Path::hasDereference)) {
                context.error("layout.path.selecting.dereference");
                return Stream.empty();
            }
            boolean hasSequenceWithIndexPathElement = paths.stream().anyMatch(
                path -> path.taken().stream()
                    .anyMatch(
                        pet -> pet instanceof PathElementType.IndexSequenceElementType
                            || pet instanceof PathElementType.RangeSequenceElementType)
            );
            if (hasSequenceWithIndexPathElement) {
                context.error("layout.path.selecting.sequence.index");
                return Stream.empty();
            }
            paths.forEach(p -> result.add(p.selected()));
        }
        return result.build();
    }
}
