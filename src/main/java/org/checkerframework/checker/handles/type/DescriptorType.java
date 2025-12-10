package org.checkerframework.checker.handles.type;

import org.checkerframework.checker.handles.util.CollectionSupport;
import org.checkerframework.checker.nullness.qual.Nullable;

import javax.lang.model.util.Types;
import java.util.ArrayList;
import java.util.List;

public record DescriptorType(@Nullable LayoutType resultLayout, List<LayoutType> argumentLayouts) implements Type {
    @Override
    public boolean isSameType(Type other, Types types) {
        if (!(other instanceof DescriptorType(_, var al))) {
            return false;
        }
        return  hasSameResultLayout((DescriptorType) other, types)
            && CollectionSupport.pairwiseEqual(argumentLayouts(), al, (a, b) -> a.isSameType(b, types));
    }

    private boolean hasSameResultLayout(DescriptorType other, Types types) {
        LayoutType n = resultLayout();
        LayoutType on = other.resultLayout();
        if (n == null && on == null) {
            return true;
        }
        if (n == null || on == null) {
            return false;
        }
        return n.isSameType(on, types);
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
        String r = resultLayout() == null ? "" : resultLayout().toString();
        return "(" + CollectionSupport.joinToString(argumentLayouts(), Object::toString, ",") + ")" + r;
    }
}
