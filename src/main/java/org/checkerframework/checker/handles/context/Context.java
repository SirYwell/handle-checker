package org.checkerframework.checker.handles.context;

import com.sun.source.tree.Tree;
import org.checkerframework.checker.compilermsgs.qual.CompilerMessageKey;
import org.checkerframework.checker.handles.HandleChecker;
import org.checkerframework.common.basetype.BaseTypeChecker;
import org.checkerframework.framework.type.AnnotatedTypeFactory;

import javax.annotation.processing.ProcessingEnvironment;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface Context {

    default BaseTypeChecker checker() {
        return typeFactory().getChecker();
    }

    default ProcessingEnvironment processingEnv() {
        return typeFactory().getProcessingEnv();
    }

    AnnotatedTypeFactory typeFactory();

    default <T extends AnnotatedTypeFactory> Optional<T> typeFactory(Class<? extends T> clazz) {
        AnnotatedTypeFactory factory = typeFactory();
        if (clazz.isInstance(factory)) {
            return Optional.of(clazz.cast(factory));
        }
        return Optional.empty();
    }

    Tree tree();

    default void error(@CompilerMessageKey String messageKey, Object... args) {
        checker().reportError(tree(), messageKey, args);
    }

    default boolean failIfAnyEmpty(Collection<?>... collections) {
        if (!checker().getBooleanOption(HandleChecker.FAIL_ON_EMPTY_INPUT)) {
            return false;
        }
        for (Collection<?> collection : collections) {
            if (collection.isEmpty()) {
                error("unknown.input");
                return true;
            }
        }
        return false;
    }

    default boolean failIfAnyEmpty(Collection<? extends Collection<?>> collections) {
        if (!checker().getBooleanOption(HandleChecker.FAIL_ON_EMPTY_INPUT)) {
            return false;
        }
        for (Collection<?> collection : collections) {
            if (collection.isEmpty()) {
                error("unknown.input");
                return true;
            }
        }
        return false;
    }
}
