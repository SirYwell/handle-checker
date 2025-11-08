package org.checkerframework.checker.handles.util;

import java.lang.annotation.Annotation;
import java.util.List;
import java.util.stream.Stream;
import javax.lang.model.element.AnnotationMirror;

import org.checkerframework.checker.handles.HandleAnnotatedTypeFactory;
import org.checkerframework.checker.handles.context.Context;
import org.checkerframework.checker.handles.parser.AccessorParser;
import org.checkerframework.checker.handles.parser.Parser;
import org.checkerframework.checker.handles.parser.SignatureParser;
import org.checkerframework.checker.handles.qual.Accessor;
import org.checkerframework.checker.handles.qual.Signature;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.type.Type;
import org.checkerframework.javacutil.AnnotationBuilder;

import static org.checkerframework.javacutil.AnnotationUtils.getElementValueArray;

public enum AnnotationSupport {
    ;

    public static Stream<AccessorType> extractAccessor(AnnotationMirror annotation, Context context) {
        final List<String> signatures =
            getElementValueArray(annotation, context.typeFactory().accessorValueMethod, String.class);
        return parse(context, signatures, AccessorParser.INSTANCE);
    }

    public static Stream<SignatureType> extractSignature(AnnotationMirror annotation, Context context) {
        final List<String> signatures =
            getElementValueArray(annotation, context.typeFactory().signatureValueMethod, String.class);
        return parse(context, signatures, SignatureParser.INSTANCE);
    }

    public static Stream<? extends Type> extractType(AnnotationMirror annotation, Context context) {
        HandleAnnotatedTypeFactory factory = context.typeFactory();
        if (factory.areSameByClass(annotation, Signature.class)) {
            return extractSignature(annotation, context);
        } else if (factory.areSameByClass(annotation, Accessor.class)) {
            return extractAccessor(annotation, context);
        }
        throw new IllegalArgumentException("Unsupported annotation type: " + annotation);
    }

    private static <T extends Type> Stream<T> parse(final Context context, final List<String> list, Parser<T> parser) {
        return list.stream().map(s -> parser.parse(s, context));
    }

    public static AnnotationMirror toAccessorAnnotation(Stream<AccessorType> accessors, Context context) {
        return toAnnotation(accessors, context, Accessor.class);
    }

    public static AnnotationMirror toSignatureAnnotation(Stream<SignatureType> accessors, Context context) {
        return toAnnotation(accessors, context, Signature.class);
    }

    private static AnnotationMirror toAnnotation(final Stream<? extends Type> accessors, final Context context,
                                                 final Class<? extends Annotation> anno) {
        return new AnnotationBuilder(context.processingEnv(), anno)
            .setValue("value", accessors.map(Type::toString).toList())
            .build();
    }
}
