package org.checkerframework.checker.handles.parser;

import org.checkerframework.checker.handles.context.Context;
import org.checkerframework.checker.handles.type.LongType;
import org.checkerframework.checker.handles.type.PathElementType;
import org.checkerframework.checker.handles.type.StringType;

public enum PathElementParser implements Parser<PathElementType> {
    INSTANCE;

    @Override
    public PathElementType parse(StringReader stringReader, Context context) {
        return parsePathElement(stringReader);
    }

    private PathElementType parsePathElement(StringReader reader) {
        char peek = reader.peek();
        return switch (peek) {
            case '*' -> PathElementType.DereferenceElementType.INSTANCE;
            case '{' -> {
                PathElementType pet;
                reader.consume();
                if (reader.peek() == '#') {
                    reader.consume();
                    long l = parseNonNegative(reader);
                    pet = new PathElementType.IndexGroupElementType(new LongType(l));
                } else {
                    String s = reader.readUntil('}');
                    pet = new PathElementType.NameGroupElementType(new StringType(s));
                }
                reader.expect('}');
                yield pet;
            }
            case '[' -> {
                PathElementType pet;
                reader.consume();
                if (reader.peek() == ']') {
                    pet = PathElementType.OpenSequenceElementType.INSTANCE;
                } else {
                    long l = parseNonNegative(reader);
                    if (reader.peek() == ':') {
                        reader.consume();
                        long m = 1;
                        if (reader.peek() == '-') {
                            m = -1;
                            reader.consume();
                        }
                        long step = parseNonNegative(reader) * m;
                        pet = new PathElementType.RangeSequenceElementType(new LongType(l), new LongType(step));
                    } else {
                        pet = new PathElementType.IndexSequenceElementType(new LongType(l));
                    }
                }
                reader.expect(']');
                yield pet;
            }
            default -> throw new IllegalArgumentException("illegal input " + reader);
        };
    }

    private long parseNonNegative(StringReader stringReader) {
        long alignment = 0;
        while (stringReader.hasMore()) {
            char peek = stringReader.peek();
            if (isDigit(peek)) {
                alignment = Math.addExact(Math.multiplyExact(alignment, 10), peek - '0');
                stringReader.consume();
            } else {
                break;
            }
        }
        return alignment;
    }

    private boolean isDigit(char c) {
        return '0' <= c && c <= '9';
    }
}
