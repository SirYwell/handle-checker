package org.checkerframework.checker.handles;

import java.util.Set;

import org.checkerframework.common.basetype.BaseTypeChecker;
import org.checkerframework.common.reflection.ClassValChecker;
import org.checkerframework.common.value.ValueChecker;
import org.checkerframework.framework.source.SourceChecker;

/**
 * This is the entry point for pluggable type-checking.
 */
public class VarHandleChecker extends BaseTypeChecker {

    @Override
    protected Set<Class<? extends SourceChecker>> getImmediateSubcheckerClasses() {
        return Set.of(ClassValChecker.class, ValueChecker.class, MethodHandleChecker.class);
    }
}
