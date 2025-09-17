package org.checkerframework.checker.handles.parser;

public sealed interface Parser<T> permits SignatureParser {

    T parse(String value);
}
