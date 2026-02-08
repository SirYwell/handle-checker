package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.Type;
import de.sirywell.handlechecker.util.AnnotationSupport;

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
