package org.checkerframework.checker.handles.parser;

import java.util.ArrayList;
import java.util.List;

import org.checkerframework.checker.handles.context.Context;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

public enum SignatureParser implements Parser<SignatureType> {
    INSTANCE;

    @Override
    public SignatureType parse(final Lexer lexer, final Context context) {
        lexer.expect('(');
        List<ClassType> params = new ArrayList<>();
        boolean variadic = false;
        while (lexer.peek() != ')') {
            String ident = lexer.classReferenceLike();
            if (ident.endsWith("...")) {
                ident = ident.substring(0, ident.length() - 3) + "[]";
                variadic = true;
            }
            ClassType ct = parseClassType(ident, context);
            ct = parseAdditional(ct, lexer, context);
            params.add(ct);
            if (lexer.peek() != ')') {
                if (variadic) {
                    context.error("methodhandles.signature.variadic.last");
                    throw new IllegalStateException("Variadic must be last");
                }
                lexer.expect(',', ')');
            }
        }
        lexer.expect(')');
        final String returnType = lexer.classReferenceLike();
        lexer.expectEOI();
        return new SignatureType(params, parseClassType(returnType, context), variadic);
    }

    private ClassType parseAdditional(final ClassType classType, final Lexer lexer, final Context context) {
        return classType;
    }

    private ClassType parseClassType(String ident, Context context) {
        return TypeParser.INSTANCE.parse(ident, context);
    }
}
