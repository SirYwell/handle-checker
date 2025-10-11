package org.checkerframework.checker.handles.type;

import java.util.List;
import java.util.stream.Collectors;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Types;

public record AccessorType(List<ClassType> coordinateTypes, ClassType variableType, boolean exact) implements Type {
    public AccessorType {
        coordinateTypes = List.copyOf(coordinateTypes);
    }

    public AccessorType(List<ClassType> coordinateTypes, ClassType variableType) {
        this(coordinateTypes, variableType, true);
    }

    @Override
    public String toString() {
        String pre = "(";
        if (!exact()) {
            pre = "~" + pre;
        }
        return pre + coordinateTypes.stream().map(ClassType::type).map(TypeMirror::toString).collect(Collectors.joining(",")) + ";" + variableType.type().toString() + ")";
    }

    @Override
    public boolean isSameType(final Type other, final Types types) {
        if (!(other instanceof AccessorType(List<ClassType> coords, ClassType var, boolean exactBehavior))) {
            return false;
        }
        if (exact() != exactBehavior) {
            return false;
        }
        return isSameTypeIgnoreExact(types, coords, var);
    }

    private boolean isSameTypeIgnoreExact(final Types types, final List<ClassType> coords, final ClassType var) {
        if (!variableType().isSameType(var, types)) {
            return false;
        }
        if (coordinateTypes().size() != coords.size()) {
            return false;
        }
        for (int i = 0; i < coordinateTypes().size(); i++) {
            if (!coordinateTypes().get(i).isSameType(coords.get(i), types)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean isSubtype(final Type supertype, final Types types) {
        if (!(supertype instanceof AccessorType(List<ClassType> coords, ClassType var, boolean exactBehavior))) {
            return false;
        }
        if (!exactBehavior && exact()) {
            return false;
        }
        return isSameTypeIgnoreExact(types, coords, var);
    }
}
