package org.checkerframework.checker.handles.parser;

import org.checkerframework.checker.handles.behavior.EvaluationContext;

public sealed interface Parser<T> permits AccessorParser, SignatureParser, TypeParser {

    default T parse(String value, EvaluationContext context) {
        final Lexer lexer = new Lexer(value);
        return parse(lexer, context);
    }

    T parse(Lexer lexer, EvaluationContext context);
}
