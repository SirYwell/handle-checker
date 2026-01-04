package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public record ArrayElementVarHandleFromMemoryLayoutNode(
    LayoutNode receiver,
    List<PathElementNode> path
) implements AccessorNode {

    @Override
    public Stream<AccessorType> evaluate(EvaluationContext context) {
        return new VarHandleNode(receiver(), path())
            .evaluate(context)
            .map(at -> new AccessorType(addArrayIndex(at.coordinateTypes()), at.variableType(), false));
    }

    private List<ClassType> addArrayIndex(List<ClassType> classTypes) {
        ArrayList<ClassType> copy = new ArrayList<>(classTypes);
        // we already have a long type at pos 1, just duplicated it
        copy.add(2, copy.get(1));
        return copy;
    }
}
