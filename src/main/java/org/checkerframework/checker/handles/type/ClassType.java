package org.checkerframework.checker.handles.type;

import javax.annotation.Nullable;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Types;

public record ClassType(TypeMirror type, @Nullable Type addition) implements Type {

    public ClassType(TypeMirror type) {
        this(type, null);
    }

    @Override
    public boolean isSameType(final Type other, Types types) {
        if (!(other instanceof ClassType(TypeMirror t, Type add))) {
            return false;
        }
        if (!types.isSameType(type(), t)) {
            return false;
        }
        if (addition() == null ^ add == null) {
            return false;
        }
        return addition() == null || addition().isSameType(add, types);
    }

    @Override
    public boolean isSubtype(final Type supertype, final Types types) {
        throw new UnsupportedOperationException("todo");
    }
}
