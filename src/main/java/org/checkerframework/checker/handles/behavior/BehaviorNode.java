package org.checkerframework.checker.handles.behavior;

import javax.lang.model.element.AnnotationMirror;

import org.checkerframework.checker.handles.qual.Signature;
import org.checkerframework.javacutil.AnnotationBuilder;

public interface BehaviorNode {

    default void replaceSignature(EvaluationContext context, String[] types) {
        final AnnotationMirror type = new AnnotationBuilder(context.processingEnv(), Signature.class)
            .setValue("value", types)
            .build();
        context.annotations().replaceAnnotation(type);
    }

    void evaluate(EvaluationContext context);
}
