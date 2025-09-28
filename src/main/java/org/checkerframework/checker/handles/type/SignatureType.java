package org.checkerframework.checker.handles.type;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.lang.model.type.TypeMirror;

public record SignatureType(List<ClassType> parameterTypes, ClassType returnType) implements Type {
    public SignatureType {
        parameterTypes = List.copyOf(parameterTypes);
    }

    public SignatureType appendParameterType(ClassType parameterType) {
        final List<ClassType> newParameterTypes = new ArrayList<>(parameterTypes);
        newParameterTypes.add(parameterType);
        return new SignatureType(newParameterTypes, returnType);
    }

    public SignatureType withReturnType(final ClassType newReturnType) {
        return new SignatureType(parameterTypes(), newReturnType);
    }

    @Override
    public String toString() {
        return "(" + parameterTypes.stream().map(ClassType::type).map(TypeMirror::toString).collect(Collectors.joining(",")) + ")" + returnType.type().toString();
    }
}
