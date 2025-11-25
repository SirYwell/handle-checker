package org.checkerframework.checker.handles.context;

import javax.annotation.processing.ProcessingEnvironment;

import com.sun.source.tree.Tree;
import org.checkerframework.checker.compilermsgs.qual.CompilerMessageKey;
import org.checkerframework.checker.handles.HandleAnnotatedTypeFactory;
import org.checkerframework.checker.handles.HandleChecker;
import org.checkerframework.checker.handles.behavior.ClassNode;
import org.checkerframework.framework.type.AnnotatedTypeFactory;

import java.util.Optional;

public interface Context {

    default HandleChecker checker() {
        return (HandleChecker) typeFactory().getChecker();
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
}
