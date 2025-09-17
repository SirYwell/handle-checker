package org.checkerframework.checker.handles.parser;

import java.util.ArrayList;
import java.util.List;

import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

public enum SignatureParser implements Parser<SignatureType> {
    INSTANCE;

    @Override
    public SignatureType parse(final String value) {
        final Lexer lexer = new Lexer(value);
        lexer.expect('(');
        List<ClassType> params = new ArrayList<>();
        while (lexer.peek() != ')') {
            final String ident = lexer.ident();
            params.add(new ClassType(ident));
            if (lexer.peek() != ')') {
                lexer.expect(',');
            }
        }
        lexer.expect(')');
        final String returnType = lexer.ident();
        lexer.expectEOI();
        return new SignatureType(params, new ClassType(returnType));
    }
}
