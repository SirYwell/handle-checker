package org.checkerframework.checker.handles.parser;

import java.util.ArrayList;
import java.util.List;

import org.checkerframework.checker.handles.context.Context;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

public enum SignatureParser implements Parser<SignatureType> {
    INSTANCE;

    @Override
    public SignatureType parse(final StringReader stringReader, final Context context) {
        stringReader.expect('(');
        List<ClassType> params = new ArrayList<>();
        boolean variadic = false;
        while (stringReader.peek() != ')') {
            String ident = stringReader.classReferenceLike();
            if (ident.endsWith("...")) {
                ident = ident.substring(0, ident.length() - 3) + "[]";
                variadic = true;
            }
            ClassType ct = parseClassType(ident, context);
            ct = parseAdditional(ct, stringReader, context);
            params.add(ct);
            if (stringReader.peek() != ')') {
                if (variadic) {
                    context.error("methodhandles.signature.variadic.last");
                    throw new IllegalStateException("Variadic must be last");
                }
                stringReader.expect(',', ')');
            }
        }
        stringReader.expect(')');
        final String returnType = stringReader.classReferenceLike();
        stringReader.expectEOI();
        return new SignatureType(params, parseClassType(returnType, context), variadic);
    }

    private ClassType parseAdditional(final ClassType classType, final StringReader stringReader, final Context context) {
        return classType;
    }

    private ClassType parseClassType(String ident, Context context) {
        return TypeParser.INSTANCE.parse(ident, context);
    }
}
