package org.checkerframework.checker.handles.parser;

import org.checkerframework.checker.handles.context.Context;

public sealed interface Parser<T> permits AccessorParser, LayoutParser, SignatureParser, TypeParser {

    default T parse(String value, Context context) {
        final Lexer lexer = new Lexer(value);
        return parse(lexer, context);
    }

    T parse(Lexer lexer, Context context);
}
