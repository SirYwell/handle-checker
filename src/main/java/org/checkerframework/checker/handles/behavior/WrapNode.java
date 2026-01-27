package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import javax.lang.model.type.PrimitiveType;
import javax.lang.model.type.TypeKind;
import java.util.List;
import java.util.stream.Stream;

public record WrapNode(SignatureNode receiver) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        List<SignatureType> receiver = receiver().evaluate(context).toList();
        if (context.failIfAnyEmpty(receiver)) {
            return Stream.empty();
        }
        return CollectionSupport.mapToStream(receiver, sig -> wrap(sig, context));
    }

    private SignatureType wrap(final SignatureType sig, final EvaluationContext context) {
        return new SignatureType(wrap(sig.parameterTypes(), context), wrap(sig.returnType(), context));
    }

    private List<ClassType> wrap(final List<ClassType> classes, final EvaluationContext context) {
        return classes.stream().map(pt -> wrap(pt, context)).toList();
    }

    private ClassType wrap(final ClassType clazz, final EvaluationContext context) {
        if (clazz.type() instanceof PrimitiveType pt) {
            return new ClassType(context.processingEnv().getTypeUtils().boxedClass(pt).asType());
        }
        if (clazz.type().getKind() == TypeKind.VOID) {
            return context.getTypeByName("java.lang.Void");
        }
        return clazz;
    }
}
