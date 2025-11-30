package org.checkerframework.checker.handles;

import org.checkerframework.common.basetype.BaseTypeChecker;
import org.checkerframework.common.value.ValueChecker;
import org.checkerframework.framework.source.SourceChecker;

import java.util.Set;

public class LayoutChecker extends BaseTypeChecker {

    protected Set<Class<? extends SourceChecker>> getImmediateSubcheckerClasses() {
        return Set.of(ValueChecker.class);
    }
}
