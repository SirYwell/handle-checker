package org.checkerframework.checker.handles.behavior;

import java.util.List;

import javax.lang.model.element.AnnotationMirror;

import org.checkerframework.checker.handles.qual.Signature;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.javacutil.AnnotationBuilder;

public record IdentityNode(ClassNode classNode) implements BehaviorNode {
    @Override
    public void evaluate(final EvaluationContext context) {
        String[] types = new String[classNode.types().size()];
        List<ClassType> classTypes = classNode.types();
        for (int i = 0; i < classTypes.size(); i++) {
            final ClassType type = classTypes.get(i);
            types[i] = "(" + type.fqName() + ")" + type.fqName();
        }
        final AnnotationMirror type = new AnnotationBuilder(context.processingEnv(), Signature.class)
            .setValue("value", types)
            .build();
        context.annotations().replaceAnnotation(type);
    }
}
