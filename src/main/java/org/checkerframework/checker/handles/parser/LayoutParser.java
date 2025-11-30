package org.checkerframework.checker.handles.parser;

import org.checkerframework.checker.handles.context.Context;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.LongType;
import org.checkerframework.checker.handles.type.StringType;

public enum LayoutParser implements Parser<LayoutType> {
    INSTANCE;

    @Override
    public LayoutType parse(StringReader stringReader, Context context) {
        return parseLayout(stringReader);
    }

    private LayoutType parseLayout(StringReader stringReader) {
        char peek = stringReader.peek();
        LayoutType lt = switch (peek) {
            case 'z' -> new LayoutType.NormalValueLayoutType(LayoutType.ValueLayoutKind.BOOLEAN);
            case 'b' -> new LayoutType.NormalValueLayoutType(LayoutType.ValueLayoutKind.BYTE);
            case 's' -> new LayoutType.NormalValueLayoutType(LayoutType.ValueLayoutKind.SHORT);
            case 'c' -> new LayoutType.NormalValueLayoutType(LayoutType.ValueLayoutKind.CHAR);
            case 'i' -> new LayoutType.NormalValueLayoutType(LayoutType.ValueLayoutKind.INT);
            case 'l' -> new LayoutType.NormalValueLayoutType(LayoutType.ValueLayoutKind.LONG);
            case 'f' -> new LayoutType.NormalValueLayoutType(LayoutType.ValueLayoutKind.FLOAT);
            case 'd' -> new LayoutType.NormalValueLayoutType(LayoutType.ValueLayoutKind.DOUBLE);
            default -> throw new IllegalArgumentException("illegal input " + peek);
        };
        stringReader.consume();
        if (stringReader.hasMore() && stringReader.peek() == '%') {
            stringReader.consume();
            lt = lt.withAlignment(new LongType(parseAlignment(stringReader)));
        }
        if (stringReader.hasMore() && stringReader.peek() == '(') {
            stringReader.consume();
            lt = lt.withName(new StringType(parseName(stringReader)));
        }
        return lt;
    }

    private String parseName(StringReader stringReader) {
        return stringReader.readUntil(')');
    }

    private long parseAlignment(StringReader stringReader) {
        long alignment = parsePositiveLong(stringReader);
        if (Long.bitCount(alignment) != 1) {
            throw new IllegalArgumentException("not a power of 2: " + alignment);
        }
        return alignment;
    }

    private long parsePositiveLong(StringReader stringReader) {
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
