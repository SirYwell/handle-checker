package org.checkerframework.checker.handles.behavior;

import javax.annotation.processing.ProcessingEnvironment;

import com.sun.source.tree.ExpressionTree;
import org.checkerframework.common.basetype.BaseTypeChecker;
import org.checkerframework.framework.type.AnnotatedTypeMirror;

public record EvaluationContext(
    ProcessingEnvironment processingEnv,
    AnnotatedTypeMirror annotations,
    BaseTypeChecker checker,
    ExpressionTree expressionTree
) {
}
