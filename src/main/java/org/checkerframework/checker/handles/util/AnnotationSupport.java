package org.checkerframework.checker.handles.util;

import org.checkerframework.checker.handles.HandleAnnotatedTypeFactory;
import org.checkerframework.checker.handles.LayoutAnnotatedTypeFactory;
import org.checkerframework.checker.handles.context.Context;
import org.checkerframework.checker.handles.parser.AccessorParser;
import org.checkerframework.checker.handles.parser.DescriptorParser;
import org.checkerframework.checker.handles.parser.LayoutParser;
import org.checkerframework.checker.handles.parser.Parser;
import org.checkerframework.checker.handles.parser.PathElementParser;
import org.checkerframework.checker.handles.parser.SignatureParser;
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
import org.checkerframework.framework.type.AnnotatedTypeFactory;
import org.checkerframework.javacutil.AnnotationBuilder;

import javax.lang.model.element.AnnotationMirror;
import java.lang.annotation.Annotation;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.checkerframework.javacutil.AnnotationUtils.getElementValueArray;

public enum AnnotationSupport {
    ;

    public static Stream<AccessorType> extractAccessor(AnnotationMirror annotation, Context context) {
        HandleAnnotatedTypeFactory factory = context.typeFactory(HandleAnnotatedTypeFactory.class).orElseThrow();
        final List<String> signatures =
            getElementValueArray(annotation, factory.accessorValueMethod, String.class);
        return parse(context, signatures, AccessorParser.INSTANCE);
    }

    public static Stream<SignatureType> extractSignature(AnnotationMirror annotation, Context context) {
        HandleAnnotatedTypeFactory factory = context.typeFactory(HandleAnnotatedTypeFactory.class).orElseThrow();
        final List<String> signatures =
            getElementValueArray(annotation, factory.signatureValueMethod, String.class);
        return parse(context, signatures, SignatureParser.INSTANCE);
    }

    public static Stream<LayoutType> extractLayout(AnnotationMirror annotation, Context context) {
        LayoutAnnotatedTypeFactory factory = context.typeFactory(LayoutAnnotatedTypeFactory.class).orElseThrow();
        final List<String> signatures =
            getElementValueArray(annotation, factory.layoutValueMethod, String.class);
        return parse(context, signatures, LayoutParser.INSTANCE);
    }

    public static Stream<DescriptorType> extractDescriptor(AnnotationMirror annotation, Context context) {
        LayoutAnnotatedTypeFactory factory = context.typeFactory(LayoutAnnotatedTypeFactory.class).orElseThrow();
        final List<String> signatures =
            getElementValueArray(annotation, factory.descriptorValueMethod, String.class);
        return parse(context, signatures, DescriptorParser.INSTANCE);
    }

    public static Stream<PathElementType> extractPathElement(AnnotationMirror annotation, Context context) {
        LayoutAnnotatedTypeFactory factory = context.typeFactory(LayoutAnnotatedTypeFactory.class).orElseThrow();
        final List<String> signatures =
            getElementValueArray(annotation, factory.pathElementValueMethod, String.class);
        return parse(context, signatures, PathElementParser.INSTANCE);
    }

    public static Stream<? extends Type> extractType(AnnotationMirror annotation, Context context) {
        AnnotatedTypeFactory factory = context.typeFactory();
        if (factory.areSameByClass(annotation, Signature.class)) {
            return extractSignature(annotation, context);
        } else if (factory.areSameByClass(annotation, Accessor.class)) {
            return extractAccessor(annotation, context);
        } else if (factory.areSameByClass(annotation, Layout.class)) {
            return extractLayout(annotation, context);
        } else if (factory.areSameByClass(annotation, Descriptor.class)) {
            return extractDescriptor(annotation, context);
        } else if (factory.areSameByClass(annotation, PathElement.class)) {
            return extractPathElement(annotation, context);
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

    public static AnnotationMirror toLayoutAnnotation(Stream<LayoutType> accessors, Context context) {
        return toAnnotation(accessors, context, Layout.class);
    }

    public static AnnotationMirror toDescriptorAnnotation(Stream<DescriptorType> accessors, Context context) {
        return toAnnotation(accessors, context, Descriptor.class);
    }

    public static AnnotationMirror toPathElementAnnotation(Stream<PathElementType> accessors, Context context) {
        return toAnnotation(accessors, context, PathElement.class);
    }

    private static AnnotationMirror toAnnotation(final Stream<? extends Type> accessors, final Context context,
                                                 final Class<? extends Annotation> anno) {
        return new AnnotationBuilder(context.processingEnv(), anno)
            .setValue("value", accessors.map(Type::toString).toList())
            .build();
    }

    public static AnnotationMirror intersection(
        AnnotationMirror a,
        AnnotationMirror b,
        Class<? extends Annotation> bottom,
        Context context
    ) {
        Stream<String> s1 = AnnotationSupport.extractType(a, context)
            .map(Object::toString);
        Set<String> s2 = AnnotationSupport.extractType(b, context)
            .map(Object::toString)
            .collect(Collectors.toSet());
        List<String> list = s1.filter(s2::contains).toList();
        if (list.isEmpty()) {
            return new AnnotationBuilder(context.processingEnv(), bottom).build();
        }
        return new AnnotationBuilder(context.processingEnv(), a)
            .setValue("value", list)
            .build();
    }

    public static AnnotationMirror union(
        AnnotationMirror a,
        AnnotationMirror b,
        Context context
    ) {
        Stream<String> s1 = AnnotationSupport.extractType(a, context)
            .map(Object::toString);
        Stream<String> s2 = AnnotationSupport.extractType(b, context)
            .map(Object::toString);
        List<String> list = Stream.concat(s1, s2).distinct().toList();
        return new AnnotationBuilder(context.processingEnv(), a)
            .setValue("value", list)
            .build();
    }
}
