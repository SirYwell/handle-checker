package de.sirywell.handlechecker.util;

import com.sun.source.tree.ExpressionTree;
import de.sirywell.handlechecker.behavior.BehaviorNode;
import de.sirywell.handlechecker.behavior.NormalNode;
import de.sirywell.handlechecker.context.ParseContext;
import de.sirywell.handlechecker.type.Type;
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
