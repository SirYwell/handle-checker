package org.checkerframework.checker.handles.parser;

import static java.lang.Character.isJavaIdentifierPart;

public class Lexer {
    private int pos;
    private String value;

    public Lexer(String value) {
        this.pos = 0;
        this.value = value;
    }

    public void expect(char c) {
        if (pos < value.length() && value.charAt(pos) == c) {
            pos++;
            return;
        }
        throw new IllegalArgumentException("Expected '" + c + "' at position " + pos + " in '" + value + "'");
    }

    public String ident() {
        int start = pos;
        while (pos < value.length() && (isJavaIdentifierPart(value.charAt(pos)) || value.charAt(pos) == '.')) {
            pos++;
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
}
