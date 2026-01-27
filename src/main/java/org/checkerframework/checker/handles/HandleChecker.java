package org.checkerframework.checker.handles;

import java.util.Set;

import org.checkerframework.common.basetype.BaseTypeChecker;
import org.checkerframework.common.reflection.ClassValChecker;
import org.checkerframework.common.value.ValueChecker;
import org.checkerframework.framework.source.SourceChecker;
import org.checkerframework.framework.source.SupportedOptions;

/**
 * This is the entry point for pluggable type-checking.
 */
@SupportedOptions({
    HandleChecker.FAIL_ON_EMPTY_INPUT
})
public class HandleChecker extends BaseTypeChecker {
    public static final String FAIL_ON_EMPTY_INPUT = "failOnEmptyInput";
    @Override
    protected Set<Class<? extends SourceChecker>> getImmediateSubcheckerClasses() {
        return Set.of(ClassValChecker.class, ValueChecker.class, LayoutChecker.class);
    }
}
