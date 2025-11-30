package org.checkerframework.checker.handles.parser;

import org.checkerframework.checker.handles.context.Context;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.LongType;
import org.checkerframework.checker.handles.type.StringType;

public enum LayoutParser implements Parser<LayoutType> {
    INSTANCE;

    @Override
    public LayoutType parse(Lexer lexer, Context context) {
        return parseLayout(lexer);
    }

    private LayoutType parseLayout(Lexer lexer) {
        char peek = lexer.peek();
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
        lexer.consume();
        if (lexer.hasMore() && lexer.peek() == '%') {
            lexer.consume();
            lt = lt.withAlignment(new LongType(parseAlignment(lexer)));
        }
        if (lexer.hasMore() && lexer.peek() == '(') {
            lexer.consume();
            lt = lt.withName(new StringType(parseName(lexer)));
        }
        return lt;
    }

    private String parseName(Lexer lexer) {
        return lexer.readUntil(')');
    }

    private long parseAlignment(Lexer lexer) {
        long alignment = parsePositiveLong(lexer);
        if (Long.bitCount(alignment) != 1) {
            throw new IllegalArgumentException("not a power of 2: " + alignment);
        }
        return alignment;
    }

    private long parsePositiveLong(Lexer lexer) {
        long alignment = 0;
        while (lexer.hasMore()) {
            char peek = lexer.peek();
            if (isDigit(peek)) {
                alignment = Math.addExact(Math.multiplyExact(alignment, 10), peek - '0');
                lexer.consume();
            } else {
                break;
            }
        }
        return alignment;
    }

    private boolean isDigit(char c) {
        return '0' <= c && c <= '9';
    }

    private LayoutType parseComplex(Lexer lexer) {
        lexer.consume();
        if (isDigit(lexer.peek())) {
            // return parseSequenceLayout();
        }
        return null;
    }
}
