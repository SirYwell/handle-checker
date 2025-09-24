package org.checkerframework.checker.handles.parser;

import java.util.ArrayList;
import java.util.List;

import org.checkerframework.checker.handles.behavior.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

public enum SignatureParser implements Parser<SignatureType> {
    INSTANCE;

    @Override
    public SignatureType parse(final String value, final EvaluationContext context) {
        final Lexer lexer = new Lexer(value);
        lexer.expect('(');
        List<ClassType> params = new ArrayList<>();
        while (lexer.peek() != ')') {
            final String ident = lexer.classReferenceLike();
            params.add(parseClassReference(ident, context));
            if (lexer.peek() != ')') {
                lexer.expect(',', ')');
            }
        }
        lexer.expect(')');
        final String returnType = lexer.classReferenceLike();
        lexer.expectEOI();
        return new SignatureType(params, parseClassReference(returnType, context));
    }

    private ClassType parseClassReference(String ident, EvaluationContext context) {
        return TypeParser.INSTANCE.parse(ident, context);
    }
}
