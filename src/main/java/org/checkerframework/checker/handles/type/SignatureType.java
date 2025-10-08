package org.checkerframework.checker.handles.type;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Types;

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

    @Override
    public boolean isSameType(final Type other, final Types types) {
        if (!(other instanceof SignatureType(List<ClassType> params, ClassType ret))) {
            return false;
        }
        if (!returnType().isSameType(ret, types)) {
            return false;
        }
        if (parameterTypes().size() != params.size()) {
            return false;
        }
        for (int i = 0; i < parameterTypes().size(); i++) {
            if (!parameterTypes().get(i).isSameType(params.get(i), types)) {
                return false;
            }
        }
        return true;
    }
}
