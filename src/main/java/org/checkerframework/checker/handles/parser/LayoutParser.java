package org.checkerframework.checker.handles.parser;

import org.checkerframework.checker.handles.context.Context;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.LongType;
import org.checkerframework.checker.handles.type.StringType;

import java.util.ArrayList;
import java.util.List;

public enum LayoutParser implements Parser<LayoutType> {
    INSTANCE;

    @Override
    public LayoutType parse(StringReader stringReader, Context context) {
        return parseLayout(stringReader);
    }

    private LayoutType parseLayout(StringReader reader) {
        char peek = reader.peek();
        LayoutType lt = switch (peek) {
            // TODO more flexible address layouts?
            case 'a' -> new LayoutType.AddressLayoutType(null, null, new LongType(8), new LongType(8));
            case 'z' -> new LayoutType.NormalValueLayoutType(LayoutType.ValueLayoutKind.BOOLEAN);
            case 'b' -> new LayoutType.NormalValueLayoutType(LayoutType.ValueLayoutKind.BYTE);
            case 's' -> new LayoutType.NormalValueLayoutType(LayoutType.ValueLayoutKind.SHORT);
            case 'c' -> new LayoutType.NormalValueLayoutType(LayoutType.ValueLayoutKind.CHAR);
            case 'i' -> new LayoutType.NormalValueLayoutType(LayoutType.ValueLayoutKind.INT);
            case 'l' -> new LayoutType.NormalValueLayoutType(LayoutType.ValueLayoutKind.LONG);
            case 'f' -> new LayoutType.NormalValueLayoutType(LayoutType.ValueLayoutKind.FLOAT);
            case 'd' -> new LayoutType.NormalValueLayoutType(LayoutType.ValueLayoutKind.DOUBLE);
            case '{' -> parseStruct(reader);
            case '|' -> parseUnion(reader);
            case '[' -> parseSequence(reader);
            case '<' -> parsePadding(reader);
            default -> throw new IllegalArgumentException("illegal input " + reader);
        };
        reader.consume();
        if (reader.hasMore() && reader.peek() == '%') {
            reader.consume();
            lt = lt.withAlignment(new LongType(parseAlignment(reader)));
        }
        if (reader.hasMore() && reader.peek() == '(') {
            reader.consume();
            lt = lt.withName(new StringType(parseName(reader)));
            reader.consume();
        }
        return lt;
    }

    private LayoutType parsePadding(StringReader reader) {
        reader.consume();
        long v = parseNonNegative(reader);
        if (v == 0) {
            throw new IllegalArgumentException("illegal zero size padding " + reader);
        }
        if (reader.peek() != '>') {
            throw new IllegalArgumentException("illegal end of padding layout " + reader);
        }
        return new LayoutType.PaddingLayoutType(new LongType(v), new LongType(1), null);
    }

    private LayoutType parseSequence(StringReader reader) {
        reader.consume();
        long ec = parseNonNegative(reader);
        reader.expect(';');
        LayoutType el = parseLayout(reader);
        if (reader.peek() != ']') {
            throw new IllegalArgumentException("illegal end of sequence layout " + reader);
        }
        return new LayoutType.SequenceType(el, null, el.alignment(), new LongType(ec));
    }

    private LayoutType.UnionType parseUnion(StringReader reader) {
        reader.consume();
        reader.expect('{');
        long alin = 1;
        List<LayoutType> members = new ArrayList<>();
        if (reader.peek() != '}') {
            while (true) {
                LayoutType e = parseLayout(reader);
                alin = Math.max(alin, e.alignment().value());
                members.add(e);
                if (reader.peek() == '}') {
                    break;
                }
                reader.expect(',');
            }
        }
        return new LayoutType.UnionType(members, null, new LongType(alin));
    }

    private LayoutType.StructType parseStruct(StringReader reader) {
        reader.consume();
        long size = 0;
        long alin = 1;
        List<LayoutType> members = new ArrayList<>();
        if (reader.peek() != '}') {
            while (true) {
                LayoutType e = parseLayout(reader);
                if (size % e.alignment().value() != 0) {
                    throw new IllegalStateException("illegal alignment");
                }
                alin = Math.max(alin, e.alignment().value());
                size += e.size().value();
                members.add(e);
                if (reader.peek() == '}') {
                    break;
                }
                reader.expect(',');
            }
        }
        return new LayoutType.StructType(members, null, new LongType(alin));
    }

    private String parseName(StringReader stringReader) {
        return stringReader.readUntil(')');
    }

    private long parseAlignment(StringReader stringReader) {
        long alignment = parseNonNegative(stringReader);
        if (Long.bitCount(alignment) != 1) {
            throw new IllegalArgumentException("not a power of 2: " + alignment + "; " + stringReader);
        }
        return alignment;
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

    private LayoutType parseComplex(StringReader stringReader) {
        stringReader.consume();
        if (isDigit(stringReader.peek())) {
            // return parseSequenceLayout();
        }
        return null;
    }
}
