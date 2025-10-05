package org.checkerframework.checker.handles.type;

import java.util.List;
import java.util.stream.Collectors;
import javax.lang.model.type.TypeMirror;

public record AccessorType(List<ClassType> coordinateTypes, ClassType variableType) implements Type {
    public AccessorType {
        coordinateTypes = List.copyOf(coordinateTypes);
    }

    @Override
    public String toString() {
        return "(" + coordinateTypes.stream().map(ClassType::type).map(TypeMirror::toString).collect(Collectors.joining(",")) + ";" + variableType.type().toString() + ")";
    }
}
