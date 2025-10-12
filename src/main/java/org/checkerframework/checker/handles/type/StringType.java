package org.checkerframework.checker.handles.type;

import javax.lang.model.util.Types;

public record StringType(String value) implements Type {
    @Override
    public boolean isSameType(final Type other, final Types types) {
        return other instanceof StringType(String otherValue) && value.equals(otherValue);
    }

    @Override
    public boolean isSubtype(final Type supertype, final Types types) {
        return isSameType(supertype, types);
    }
}
