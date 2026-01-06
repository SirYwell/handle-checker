package org.checkerframework.checker.handles.type;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.dataflow.qual.Pure;

import javax.lang.model.util.Types;
import java.util.List;

import static org.checkerframework.checker.handles.util.CollectionSupport.joinToString;
import static org.checkerframework.checker.handles.util.CollectionSupport.pairwiseEqual;

public sealed interface LayoutType extends Type {

    @Pure @Nullable StringType name();

    default boolean hasSameName(LayoutType other, Types types) {
        StringType n = name();
        StringType on = other.name();
        if (n == null && on == null) {
            return true;
        }
        if (n == null || on == null) {
            return false;
        }
        return n.isSameType(on, types);
    }

    LongType size();

    LongType alignment();

    LayoutType withName(@Nullable StringType name);

    LayoutType withAlignment(LongType alignment);

    @Override
    default boolean isSubtype(Type supertype, Types types) {
        // TODO
        return isSameType(supertype, types);
    }

    default String formattedName() {
        StringType n = name();
        if (n == null) {
            return "";
        }
        return "(" + n.value() + ")";
    }

    boolean alignmentCompatible(long value);

    default boolean hasName(StringType stringType) {
        return name() instanceof StringType(String value) && stringType.value().equals(value);
    }

    sealed interface GroupLayoutType extends LayoutType {
        List<LayoutType> members();
    }

    record StructType(List<LayoutType> members, @Nullable StringType name, LongType alignment) implements GroupLayoutType {
        @Override
        public LongType size() {
            return new LongType(members().stream().map(LayoutType::size).mapToLong(LongType::value).sum());
        }

        @Override
        public StructType withName(StringType name) {
            return new StructType(members, name, alignment);
        }

        @Override
        public StructType withAlignment(LongType alignment) {
            return new StructType(members, name, alignment);
        }

        @Override
        public boolean alignmentCompatible(long value) {
            return members().stream()
                .mapToLong(l -> l.alignment().value())
                .allMatch(v -> v <= value);
        }

        @Override
        public boolean isSameType(Type other, Types types) {
            if (!(other instanceof StructType(var om, var _, var oa))) {
                return false;
            }
            return alignment().isSameType(oa, types) && hasSameName((LayoutType) other, types)
                && pairwiseEqual(members(), om, (a, b) -> a.isSameType(b, types));
        }

        @Override
        public String toString() {
            return "{" + joinToString(members(), Object::toString, ",") + "}%" + alignment().value() + formattedName();
        }
    }

    record UnionType(List<LayoutType> members, @Nullable StringType name, LongType alignment) implements GroupLayoutType {
        @Override
        public LongType size() {
            return new LongType(members().stream().map(LayoutType::size).mapToLong(LongType::value).max().orElseThrow());
        }

        @Override
        public UnionType withName(StringType name) {
            return new UnionType(members, name, alignment);
        }

        @Override
        public UnionType withAlignment(LongType alignment) {
            return new UnionType(members, name, alignment);
        }

        @Override
        public boolean isSameType(Type other, Types types) {
            if (!(other instanceof UnionType(var om, var _, var oa))) {
                return false;
            }
            return alignment().isSameType(oa, types) && hasSameName((LayoutType) other, types)
                // TODO is order relevant here??
                && pairwiseEqual(members(), om, (a, b) -> a.isSameType(b, types));
        }

        @Override
        public String toString() {
            return "|{" + joinToString(members(), Object::toString, ",") + "}%" + alignment().value() + formattedName();
        }

        @Override
        public boolean alignmentCompatible(long value) {
            return members().stream()
                .mapToLong(l -> l.alignment().value())
                .allMatch(v -> v <= value);
        }
    }

    record SequenceType(LayoutType elementType, @Nullable StringType name, LongType alignment,
                        LongType elementCount) implements LayoutType {
        @Override
        public LongType size() {
            return new LongType(elementType().size().value() * elementCount().value());
        }

        @Override
        public SequenceType withName(StringType name) {
            return new SequenceType(elementType, name, alignment, elementCount);
        }

        @Override
        public SequenceType withAlignment(LongType alignment) {
            return new SequenceType(elementType, name, alignment, elementCount);
        }

        public SequenceType withElementCount(LongType elementCount) {
            return new SequenceType(elementType, name, alignment, elementCount);
        }

        @Override
        public boolean isSameType(Type other, Types types) {
            if (!(other instanceof SequenceType(var om, var _, var oa, var oc))) {
                return false;
            }
            return elementCount().isSameType(oc, types)
                && alignment().isSameType(oa, types)
                && hasSameName((LayoutType) other, types)
                && elementType().isSameType(om, types);
        }

        @Override
        public boolean alignmentCompatible(long value) {
            return elementType().alignment().value() <= value;
        }

        @Override
        public String toString() {
            return "[" + elementCount().value() + ";" + elementType() + "]%" + alignment().value() + formattedName();
        }
    }

    record PaddingLayoutType(LongType size, LongType alignment, @Nullable StringType name) implements LayoutType {

        @Override
        public LayoutType withName(@Nullable StringType name) {
            return new PaddingLayoutType(size, alignment, name);
        }

        @Override
        public LayoutType withAlignment(LongType alignment) {
            return new PaddingLayoutType(size, alignment, name);
        }

        @Override
        public boolean alignmentCompatible(long value) {
            // padding layouts accept every alignment
            return true;
        }

        @Override
        public boolean isSameType(Type other, Types types) {
            if (!(other instanceof PaddingLayoutType(var os, var oa, _))) {
                return false;
            }
            return size().isSameType(os, types) && alignment().isSameType(oa, types) && hasSameName((LayoutType) other, types);
        }

        @Override
        public String toString() {
            return "<" + size().value() + ">%" + alignment().value() + formattedName();
        }
    }

    sealed interface ValueLayoutType extends LayoutType {
        @Override
        ValueLayoutType withName(StringType name);

        @Override
        ValueLayoutType withAlignment(LongType alignment);

        @Override
        default boolean alignmentCompatible(long value) {
            // value layouts accept every alignment
            return true;
        }
    }

    record AddressLayoutType(@Nullable LayoutType targetLayout, @Nullable StringType name, LongType size,
                             LongType alignment) implements ValueLayoutType {
        @Override
        public AddressLayoutType withName(StringType name) {
            return new AddressLayoutType(targetLayout, name, size, alignment);
        }

        @Override
        public AddressLayoutType withAlignment(LongType alignment) {
            return new AddressLayoutType(targetLayout, name, size, alignment);
        }

        @Override
        public boolean isSameType(Type other, Types types) {
            if (!(other instanceof AddressLayoutType(var ot, var _, var os, var oa))) {
                return false;
            }
            return size().isSameType(os, types)
                && alignment().isSameType(oa, types)
                && hasSameName((LayoutType) other, types)
                && hasTargetEqualTo(ot, types);
        }

        private boolean hasTargetEqualTo(LayoutType otherTargetLayout, Types types) {
            if (targetLayout() == null) {
                return otherTargetLayout == null;
            }
            return targetLayout().isSameType(otherTargetLayout, types);
        }

        @Override
        public String toString() {
            String suffix = "";
            if (targetLayout() != null) {
                suffix = ":" + targetLayout();
            }
            return "a%" + alignment().value() + formattedName() + suffix;
        }

        public LayoutType withTargetLayout(LayoutType layoutType) {
            return new AddressLayoutType(layoutType, name, size, alignment);
        }
    }

    record NormalValueLayoutType(ValueLayoutKind type, @Nullable StringType name, LongType alignment) implements ValueLayoutType {

        public NormalValueLayoutType(ValueLayoutKind type) {
            this(type, null, new LongType(type.size));
        }

        @Override
        public LongType size() {
            return new LongType(type().size);
        }

        @Override
        public NormalValueLayoutType withName(StringType name) {
            return new NormalValueLayoutType(type, name, alignment);
        }

        @Override
        public NormalValueLayoutType withAlignment(LongType alignment) {
            return new NormalValueLayoutType(type, name, alignment);
        }

        @Override
        public boolean isSameType(Type other, Types types) {
            if (!(other instanceof NormalValueLayoutType(var ot, var o_n, var oa))) {
                return false;
            }
            // TODO target layout
            return type() == ot
                && alignment().isSameType(oa, types)
                && hasSameName((LayoutType) other, types);
        }

        @Override
        public String toString() {
            return type().symbol + "%" + alignment().value() + formattedName();
        }
    }

    enum ValueLayoutKind {
        BOOLEAN(1, 'z'),
        BYTE(1, 'b'),
        SHORT(2, 's'),
        CHAR(2, 'c'),
        INT(4, 'i'),
        LONG(8, 'l'),
        FLOAT(4, 'f'),
        DOUBLE(8, 'd');

        private final int size;
        private final char symbol;

        ValueLayoutKind(int size, char symbol) {
            this.size = size;
            this.symbol = symbol;
        }
    }

}
