package org.checkerframework.checker.handles.type;

import javax.lang.model.util.Types;

public record IntType(int value) implements Type {
    @Override
    public boolean isSameType(final Type other, final Types types) {
        return other instanceof IntType(int otherValue) && value == otherValue;
    }

    @Override
    public boolean isSubtype(final Type supertype, final Types types) {
        return isSameType(supertype, types);
    }
}
