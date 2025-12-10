package org.checkerframework.checker.handles.parser;

import java.util.ArrayList;
import java.util.List;

import org.checkerframework.checker.handles.context.Context;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.DescriptorType;
import org.checkerframework.checker.handles.type.LayoutType;

public enum DescriptorParser implements Parser<DescriptorType> {
    INSTANCE;

    @Override
    public DescriptorType parse(final StringReader reader, final Context context) {
        reader.expect('(');
        List<LayoutType> params = new ArrayList<>();
        while (reader.peek() != ')') {
            LayoutType ct = LayoutParser.INSTANCE.parse(reader, context);
            params.add(ct);
            if (reader.peek() != ')') {
                reader.expect(',', ')');
            }
        }
        reader.expect(')');
        LayoutType resLayout;
        if (reader.hasMore()) {
            resLayout = LayoutParser.INSTANCE.parse(reader, context);
        } else {
            resLayout = null;
        }
        return new DescriptorType(resLayout, params);
    }

    private LayoutType parseLayout(String ident, Context context) {
        return LayoutParser.INSTANCE.parse(ident, context);
    }
}
