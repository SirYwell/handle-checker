package org.checkerframework.checker.handles.behavior;

import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.type.TypeMirror;

import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.Tree;
import org.checkerframework.checker.compilermsgs.qual.CompilerMessageKey;
import org.checkerframework.common.basetype.BaseTypeChecker;
import org.checkerframework.framework.type.AnnotatedTypeFactory;
import org.checkerframework.framework.type.AnnotatedTypeMirror;

public record EvaluationContext(
    AnnotatedTypeFactory typeFactory,
    AnnotatedTypeMirror annotations,
    Tree tree
) {

    public ProcessingEnvironment processingEnv() {
        return this.typeFactory.getProcessingEnv();
    }

    public BaseTypeChecker checker() {
        return this.typeFactory().getChecker();
    }

    public void error(@CompilerMessageKey String messageKey, Object... args) {
        checker().reportError(tree(), messageKey, args);
    }
}
