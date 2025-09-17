package org.checkerframework.checker.handles.behavior;

import javax.annotation.processing.ProcessingEnvironment;

import org.checkerframework.framework.type.AnnotatedTypeMirror;

public record EvaluationContext(ProcessingEnvironment processingEnv, AnnotatedTypeMirror annotations) {
}
