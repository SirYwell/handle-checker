package org.checkerframework.checker.handles.behavior;

import java.util.stream.Stream;
import javax.lang.model.element.AnnotationMirror;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.qual.Accessor;
import org.checkerframework.checker.handles.qual.Signature;
import org.checkerframework.checker.handles.type.AccessorType;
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

    default void replaceAccessor(EvaluationContext context, String[] types) {
        if (types.length == 0) {
            return;
        }
        final AnnotationMirror type = new AnnotationBuilder(context.processingEnv(), Accessor.class)
            .setValue("value", types)
            .build();
        context.annotations().replaceAnnotation(type);
    }

    default void replaceSignature(EvaluationContext context, Stream<SignatureType> types) {
        replaceSignature(context, types.map(SignatureType::toString).toArray(String[]::new));
    }

    default void replaceAccessor(EvaluationContext context, Stream<AccessorType> types) {
        replaceAccessor(context, types.map(AccessorType::toString).toArray(String[]::new));
    }

    void apply(EvaluationContext context);

    Stream<T> evaluate(EvaluationContext context);
}
