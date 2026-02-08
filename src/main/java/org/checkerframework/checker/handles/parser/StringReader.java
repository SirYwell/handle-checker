package org.checkerframework.checker.handles.parser;

import static java.lang.Character.isJavaIdentifierPart;

public class StringReader {
    private int pos;
    private final String value;

    public StringReader(String value) {
        this.pos = 0;
        this.value = value;
    }

    public void expect(char c, char... alternatives) {
        if (pos < value.length() && value.charAt(pos) == c) {
            pos++;
            return;
        }
        StringBuilder expected = new StringBuilder("'" + c + "'");
        for (char alt : alternatives) {
            expected.append(" or '").append(alt).append("'");
        }
        throw new IllegalArgumentException("Expected " + expected + " at position " + pos + " in '" + value + "'");
    }

    public String classReferenceLike() {
        int start = pos;
        while (pos < value.length() && (isJavaIdentifierPart(value.charAt(pos)) || value.charAt(pos) == '.')) {
            pos++;
        }
        while (pos + 1 < value.length() && value.charAt(pos) == '[' && value.charAt(pos + 1) == ']') {
            pos += 2;
        }
        return value.substring(start, pos);
    }

    public char peek() {
        return value.charAt(pos);
    }

    public void expectEOI() {
        if (pos != value.length()) {
            throw new IllegalArgumentException("Expected end of input at position " + pos + " in '" + value + "'");
        }
    }

    public void consume() {
        this.pos++;
    }

    public boolean hasMore() {
        return pos < value.length();
    }

    public String readUntil(char c) {
        int s = pos;
        while (hasMore()) {
            if (peek() == c) {
                return value.substring(s, pos);
            }
            consume();
        }
        throw new IllegalStateException("unexpected eoi");
    }

    @Override
    public String toString() {
        return "StringReader[pos=" + this.pos + ",content=" + this.value + "]";
    }
}
