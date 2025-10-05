package org.checkerframework.checker.handles.parser;

import org.checkerframework.checker.handles.behavior.EvaluationContext;

public sealed interface Parser<T> permits AccessorParser, SignatureParser, TypeParser {

    T parse(String value, EvaluationContext context);
}
