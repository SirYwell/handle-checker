package org.checkerframework.checker.handles.type;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Types;

public record SignatureType(List<ClassType> parameterTypes, ClassType returnType, boolean variadic) implements Type {
    public SignatureType {
        parameterTypes = List.copyOf(parameterTypes);
    }

    public SignatureType(List<ClassType> parameterTypes, ClassType returnType) {
        this(parameterTypes, returnType, false);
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
        String params = parameterTypes().stream()
            .map(ClassType::type)
            .map(TypeMirror::toString)
            .collect(Collectors.joining(","));
        if (variadic()) {
            params = params.substring(0, params.length() - 2) + "...";
        }
        return "(" + params + ")" + returnType().type().toString();
    }

    @Override
    public boolean isSameType(final Type other, final Types types) {
        if (!(other instanceof SignatureType(List<ClassType> params, ClassType ret, boolean var))) {
            return false;
        }
        if (variadic() != var) {
            return false;
        }
        return isSameIgnoringVariadic(types, params, ret);
    }

    private boolean isSameIgnoringVariadic(final Types types, final List<ClassType> params, final ClassType ret) {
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

    @Override
    public boolean isSubtype(final Type supertype, final Types types) {
        if (!(supertype instanceof SignatureType(List<ClassType> params, ClassType ret, boolean var))) {
            return false;
        }
        if (!variadic() && var) {
            return false;
        }
        return isSameIgnoringVariadic(types, params, ret);
    }
}
