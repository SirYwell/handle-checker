package de.sirywell.handlechecker;

import org.checkerframework.common.basetype.BaseTypeChecker;
import org.checkerframework.common.value.ValueChecker;
import org.checkerframework.framework.source.SourceChecker;
import org.checkerframework.framework.source.SupportedOptions;

import java.util.Set;

@SupportedOptions({
    HandleChecker.FAIL_ON_EMPTY_INPUT
})
public class LayoutChecker extends BaseTypeChecker {

    protected Set<Class<? extends SourceChecker>> getImmediateSubcheckerClasses() {
        return Set.of(ValueChecker.class);
    }
}
