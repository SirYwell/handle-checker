package de.sirywell.handlechecker.parser;

import de.sirywell.handlechecker.context.Context;

public sealed interface Parser<T> permits AccessorParser, DescriptorParser, LayoutParser, PathElementParser, SignatureParser, TypeParser {

    default T parse(String value, Context context) {
        final StringReader stringReader = new StringReader(value);
        return parse(stringReader, context);
    }

    T parse(StringReader stringReader, Context context);
}
