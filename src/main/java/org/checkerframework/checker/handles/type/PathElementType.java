package org.checkerframework.checker.handles.type;

import javax.lang.model.util.Types;

public sealed interface PathElementType extends Type {

    @Override
    default boolean isSubtype(Type supertype, Types types) {
        return isSameType(supertype, types);
    }

    enum DereferenceElementType implements PathElementType {
        INSTANCE;

        @Override
        public boolean isSameType(Type other, Types types) {
            return other == INSTANCE;
        }

        @Override
        public String toString() {
            return "*";
        }
    }

    sealed interface GroupElementType extends PathElementType {

    }

    record IndexGroupElementType(LongType index) implements GroupElementType {

        @Override
        public boolean isSameType(Type other, Types types) {
            return other instanceof IndexGroupElementType(LongType oi) && index().isSameType(oi, types);
        }

        @Override
        public String toString() {
            return "{#" + index().value() + "}";
        }
    }

    record NameGroupElementType(StringType name) implements GroupElementType {

        @Override
        public boolean isSameType(Type other, Types types) {
            return other instanceof NameGroupElementType(StringType on) && name().isSameType(on, types);
        }

        @Override
        public String toString() {
            return "{" + name().value() + "}";
        }
    }

    sealed interface SequenceElementType extends PathElementType {

    }

    enum OpenSequenceElementType implements SequenceElementType {
        INSTANCE;

        @Override
        public boolean isSameType(Type other, Types types) {
            return other == INSTANCE;
        }

        @Override
        public String toString() {
            return "[]";
        }
    }

    record IndexSequenceElementType(LongType index) implements SequenceElementType {

        @Override
        public boolean isSameType(Type other, Types types) {
            return other instanceof IndexSequenceElementType(LongType oi) && index().isSameType(oi, types);
        }

        @Override
        public String toString() {
            return "[" + index().value() + "]";
        }
    }

    record RangeSequenceElementType(LongType start, LongType step) implements SequenceElementType {

        @Override
        public boolean isSameType(Type other, Types types) {
            return other instanceof RangeSequenceElementType(LongType oa, LongType ob)
                && start().isSameType(oa, types)
                && step().isSameType(ob, types);
        }

        @Override
        public String toString() {
            return "[" + start().value() + ":" + step().value() + "]";
        }
    }
}
