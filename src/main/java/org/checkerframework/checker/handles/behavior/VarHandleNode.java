package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.PathElementType;
import org.checkerframework.checker.handles.util.LList;
import org.checkerframework.checker.handles.util.Path;

import javax.lang.model.type.TypeKind;
import javax.sound.sampled.EnumControl;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

public record VarHandleNode(LayoutNode receiver, List<PathElementNode> elements) implements AccessorNode {

    @Override
    public Stream<AccessorType> evaluate(EvaluationContext context) {
        List<LayoutType> receiver = receiver().evaluate(context).toList();
        List<List<PathElementType>> list = elements().stream()
            .map(pen -> pen.evaluate(context).toList())
            .toList();
        if (context.failIfAnyEmpty(receiver) || context.failIfAnyEmpty(list.toArray(Collection[]::new))) {
            return Stream.empty();
        }
        LList<List<PathElementType>> elements = LList.of(list);
        Stream.Builder<AccessorType> result = Stream.builder();
        for (LayoutType r : receiver) {
            List<Path> paths = new ArrayList<>();
            if (!Path.apply(r, elements, paths::add, context)) {
                return Stream.empty();
            }
            ClassType memorySegmentType = context.getTypeByName("java.lang.foreign.MemorySegment");
            ClassType longType = new ClassType(context.primitiveType(TypeKind.LONG));
            for (Path p : paths) {
                // build backwards, then reverse
                List<ClassType> coords = new ArrayList<>();
                for (PathElementType pathElementType : p.taken()) {
                    switch (pathElementType) {
                        case PathElementType.OpenSequenceElementType.INSTANCE -> coords.add(longType);
                        case PathElementType.RangeSequenceElementType _ -> coords.add(longType);
                        default -> { } //
                    }
                }
                coords.add(longType);
                coords.add(memorySegmentType);
                ClassType variableType = ToMethodTypeNode.carrier(p.selected(), context);
                result.add(new AccessorType(coords.reversed(), variableType, false));
            }
        }
        return result.build();
    }
}
