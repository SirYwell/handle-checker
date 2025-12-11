package org.checkerframework.checker.handles;

import org.checkerframework.common.basetype.BaseTypeChecker;
import org.checkerframework.common.reflection.ClassValChecker;
import org.checkerframework.common.value.ValueChecker;
import org.checkerframework.framework.source.SourceChecker;

import java.util.Set;

/**
 * This is the entry point for pluggable type-checking.
 */
public class HandleChecker extends BaseTypeChecker {

    @Override
    protected Set<Class<? extends SourceChecker>> getImmediateSubcheckerClasses() {
        return Set.of(ClassValChecker.class, ValueChecker.class, LayoutChecker.class);
    }
}
