package org.checkerframework.checker.handles.context;

import javax.annotation.processing.ProcessingEnvironment;

import com.sun.source.tree.Tree;
import org.checkerframework.checker.compilermsgs.qual.CompilerMessageKey;
import org.checkerframework.checker.handles.HandleAnnotatedTypeFactory;
import org.checkerframework.checker.handles.HandleChecker;

public interface Context {

    default HandleChecker checker() {
        return (HandleChecker) typeFactory().getChecker();
    }

    default ProcessingEnvironment processingEnv() {
        return typeFactory().getProcessingEnv();
    }

    HandleAnnotatedTypeFactory typeFactory();

    Tree tree();

    default void error(@CompilerMessageKey String messageKey, Object... args) {
        checker().reportError(tree(), messageKey, args);
    }
}
