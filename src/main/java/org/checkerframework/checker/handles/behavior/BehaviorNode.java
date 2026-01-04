package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.qual.Accessor;
import org.checkerframework.checker.handles.qual.Descriptor;
import org.checkerframework.checker.handles.qual.Layout;
import org.checkerframework.checker.handles.qual.PathElement;
import org.checkerframework.checker.handles.qual.Signature;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.DescriptorType;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.PathElementType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.type.Type;
import org.checkerframework.checker.handles.util.DebugSupport;
import org.checkerframework.javacutil.AnnotationBuilder;

import javax.lang.model.element.AnnotationMirror;
import java.util.stream.Stream;

public interface BehaviorNode<T extends Type> {

    default void replaceSignature(EvaluationContext context, String[] types) {
        if (isEmpty(context, types)) {
            return;
        }
        final AnnotationMirror type = new AnnotationBuilder(context.processingEnv(), Signature.class)
            .setValue("value", types)
            .build();
        context.annotations().replaceAnnotation(type);
    }

    private static boolean isEmpty(EvaluationContext context, String[] types) {
        boolean isEmpty = types.length == 0;
        if (DebugSupport.WARN_ON_EMPTY && isEmpty) {
            context.checker().reportWarning(context.tree(), "node.evaluated.empty");
        }
        return isEmpty;
    }

    default void replaceAccessor(EvaluationContext context, String[] types) {
        if (isEmpty(context, types)) {
            return;
        }
        final AnnotationMirror type = new AnnotationBuilder(context.processingEnv(), Accessor.class)
            .setValue("value", types)
            .build();
        context.annotations().replaceAnnotation(type);
    }

    default void replaceLayout(EvaluationContext context, String[] types) {
        if (isEmpty(context, types)) {
            return;
        }
        final AnnotationMirror type = new AnnotationBuilder(context.processingEnv(), Layout.class)
            .setValue("value", types)
            .build();
        context.annotations().replaceAnnotation(type);
    }

    default void replaceDescriptor(EvaluationContext context, String[] types) {
        if (isEmpty(context, types)) {
            return;
        }
        final AnnotationMirror type = new AnnotationBuilder(context.processingEnv(), Descriptor.class)
            .setValue("value", types)
            .build();
        context.annotations().replaceAnnotation(type);
    }

    default void replacePathElement(EvaluationContext context, String[] types) {
        if (isEmpty(context, types)) {
            return;
        }
        final AnnotationMirror type = new AnnotationBuilder(context.processingEnv(), PathElement.class)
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

    default void replaceLayout(EvaluationContext context, Stream<LayoutType> types) {
        replaceLayout(context, types.map(LayoutType::toString).toArray(String[]::new));
    }

    default void replaceDescriptor(EvaluationContext context, Stream<DescriptorType> types) {
        replaceDescriptor(context, types.map(DescriptorType::toString).toArray(String[]::new));
    }

    default void replacePathElement(EvaluationContext context, Stream<PathElementType> types) {
        replacePathElement(context, types.map(PathElementType::toString).toArray(String[]::new));
    }

    void apply(EvaluationContext context);

    Stream<T> evaluate(EvaluationContext context);
}
