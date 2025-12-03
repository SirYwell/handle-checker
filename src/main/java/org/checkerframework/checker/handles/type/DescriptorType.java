package org.checkerframework.checker.handles.type;

import org.checkerframework.checker.handles.util.CollectionSupport;

import javax.lang.model.util.Types;
import java.util.ArrayList;
import java.util.List;

public record DescriptorType(LayoutType resultLayout, List<LayoutType> argumentLayouts) implements Type {
    @Override
    public boolean isSameType(Type other, Types types) {
        if (!(other instanceof DescriptorType(var rl, var al))) {
            return false;
        }
        return resultLayout().isSameType(rl, types)
            && CollectionSupport.pairwiseEqual(argumentLayouts(), al, (a, b) -> a.isSameType(b, types));
    }

    @Override
    public boolean isSubtype(Type supertype, Types types) {
        // TODO
        return isSameType(supertype, types);
    }

    public DescriptorType appendArgumentLayout(LayoutType argumentLayout) {
        final List<LayoutType> argumentLayouts = new ArrayList<>(argumentLayouts());
        argumentLayouts.add(argumentLayout);
        return new DescriptorType(resultLayout(), argumentLayouts);
    }

    @Override
    public String toString() {
        return "(" + CollectionSupport.joinToString(argumentLayouts(), Object::toString, ",") + ")" + resultLayout();
    }
}
