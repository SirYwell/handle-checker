package org.checkerframework.checker.handles.behavior;

import java.util.stream.Stream;
import javax.lang.model.element.AnnotationMirror;

import org.checkerframework.checker.handles.qual.Signature;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.type.Type;
import org.checkerframework.javacutil.AnnotationBuilder;

public interface BehaviorNode<T extends Type> {

    default void replaceSignature(EvaluationContext context, String[] types) {
        if (types.length == 0) {
            return;
        }
        final AnnotationMirror type = new AnnotationBuilder(context.processingEnv(), Signature.class)
            .setValue("value", types)
            .build();
        context.annotations().replaceAnnotation(type);
    }

    default void replaceSignature(EvaluationContext context, Stream<SignatureType> types) {
        replaceSignature(context, types.map(SignatureType::toString).toArray(String[]::new));
    }

    void apply(EvaluationContext context);

    Stream<T> evaluate(EvaluationContext context);
}
