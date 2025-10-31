package org.checkerframework.checker.handles.type;

import javax.lang.model.util.Types;

public enum BooleanType implements Type {
    TRUE,
    FALSE;

    @Override
    public boolean isSameType(final Type other, final Types types) {
        return this == other;
    }

    @Override
    public boolean isSubtype(final Type supertype, final Types types) {
        return isSameType(supertype, types);
    }

    public boolean value() {
        return this == TRUE;
    }
}
