package de.sirywell.handlechecker.parser;

import java.util.ArrayList;
import java.util.List;

import de.sirywell.handlechecker.context.Context;
import de.sirywell.handlechecker.type.AccessorType;
import de.sirywell.handlechecker.type.ClassType;

public enum AccessorParser implements Parser<AccessorType> {
    INSTANCE;

    @Override
    public AccessorType parse(final StringReader stringReader, final Context context) {
        boolean exact = true;
        if (stringReader.peek() == '~') {
            exact = false;
            stringReader.consume();
        }
        stringReader.expect('(');
        List<ClassType> params = new ArrayList<>();
        while (stringReader.peek() != ';') {
            final String ident = stringReader.classReferenceLike();
            params.add(parseClassReference(ident, context));
            if (stringReader.peek() != ';') {
                stringReader.expect(',', ';');
            }
        }
        stringReader.expect(';');
        final String returnType = stringReader.classReferenceLike();
        stringReader.expect(')');
        stringReader.expectEOI();
        return new AccessorType(params, parseClassReference(returnType, context), exact);
    }

    private ClassType parseClassReference(String ident, Context context) {
        return TypeParser.INSTANCE.parse(ident, context);
    }
}
