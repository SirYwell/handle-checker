package org.checkerframework.checker.handles.util;

import com.sun.source.tree.ExpressionTree;
import org.checkerframework.checker.handles.behavior.BehaviorNode;
import org.checkerframework.checker.handles.behavior.NormalNode;
import org.checkerframework.checker.handles.context.ParseContext;
import org.checkerframework.checker.handles.type.Type;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.type.AnnotatedTypeFactory;
import org.checkerframework.framework.type.AnnotatedTypeMirror;

import javax.lang.model.element.AnnotationMirror;
import java.lang.annotation.Annotation;
import java.util.List;

public enum AnnotatorSupport {
    ;

    public static @NonNull <T extends Type> BehaviorNode<T> extractType(
        AnnotatedTypeFactory factory,
        ExpressionTree node,
        Class<? extends Annotation> unknownAnno,
        BehaviorNode<T> unknown,
        BehaviorNode<T> illegal,
        Class<T> cls
    ) {
        AnnotatedTypeMirror type = factory.getAnnotatedType(node);
        AnnotationMirror annotation = type.getAnnotation(AnnotationSupport.annotationClass(cls));
        if (annotation == null) {
            if (type.hasAnnotation(unknownAnno)) {
                return unknown;
            }
            return illegal;
        }
        var context = new ParseContext(factory, node);
        List<T> normalized = AnnotationSupport
            .extractType(annotation, context, cls)
            .toList();
        return new NormalNode<>(cls, normalized);
    }
}
