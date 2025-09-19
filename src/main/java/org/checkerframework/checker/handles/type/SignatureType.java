package org.checkerframework.checker.handles.type;

import java.util.List;
import java.util.stream.Collectors;
import javax.lang.model.type.TypeMirror;

public record SignatureType(List<ClassType> parameterTypes, ClassType returnType) implements Type {
    public SignatureType {
        parameterTypes = List.copyOf(parameterTypes);
    }

    @Override
    public String toString() {
        return "(" + parameterTypes.stream().map(ClassType::type).map(TypeMirror::toString).collect(Collectors.joining(",")) + ")" + returnType.type().toString();
    }
}
