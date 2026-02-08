package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.Type;
import org.checkerframework.checker.handles.util.AnnotationSupport;

import javax.lang.model.element.AnnotationMirror;
import java.lang.annotation.Annotation;

public interface BehaviorNode<T extends Type> {

    default void replace(EvaluationContext context, EvaluationResult<?> result) {
        switch (result) {
            case IllegalResult<?> v -> {
            }
            case NormalResult<? extends Type>(var cls, var values) -> {
                Class<? extends Annotation> anno = AnnotationSupport.annotationClass(cls);
                AnnotationMirror annotation = AnnotationSupport.toAnnotation(values, context, anno);
                context.annotations().replaceAnnotation(annotation);
            }
            case UnknownResult<?> v -> {
            }
        }
    }

    default void apply(EvaluationContext context) {
        replace(context, evaluate(context));
    }

    EvaluationResult<T> evaluate(EvaluationContext context);
}
