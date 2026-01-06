package org.checkerframework.checker.handles.type;

import javax.lang.model.util.Types;

public record LongType(long value) implements Type {
    @Override
    public boolean isSameType(final Type other, final Types types) {
        return other instanceof LongType(long otherValue) && value == otherValue;
    }

    @Override
    public boolean isSubtype(final Type supertype, final Types types) {
        return isSameType(supertype, types);
    }

    public LongType max(LongType other) {
        if (value() >= other.value()) {
            return this;
        }
        return other;
    }

    public LongType mul(LongType longType) {
        return new LongType(value() * longType.value());
    }
}
