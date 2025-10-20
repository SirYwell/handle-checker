package org.checkerframework.checker.handles.parser;

import java.util.ArrayList;
import java.util.List;

import org.checkerframework.checker.handles.context.Context;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;

public enum AccessorParser implements Parser<AccessorType> {
    INSTANCE;

    @Override
    public AccessorType parse(final Lexer lexer, final Context context) {
        boolean exact = true;
        if (lexer.peek() == '~') {
            exact = false;
            lexer.consume();
        }
        lexer.expect('(');
        List<ClassType> params = new ArrayList<>();
        while (lexer.peek() != ';') {
            final String ident = lexer.classReferenceLike();
            params.add(parseClassReference(ident, context));
            if (lexer.peek() != ';') {
                lexer.expect(',', ';');
            }
        }
        lexer.expect(';');
        final String returnType = lexer.classReferenceLike();
        lexer.expect(')');
        lexer.expectEOI();
        return new AccessorType(params, parseClassReference(returnType, context), exact);
    }

    private ClassType parseClassReference(String ident, Context context) {
        return TypeParser.INSTANCE.parse(ident, context);
    }
}
