package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import javax.lang.model.type.PrimitiveType;
import javax.lang.model.type.TypeKind;
import java.util.List;

public record WrapNode(
    BehaviorNode<SignatureType> receiver
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<SignatureType> receiverResult = receiver().evaluate(context);
        if (!(receiverResult instanceof NormalResult<SignatureType>)) {
            // unknown -> unknown
            return receiverResult;
        }
        List<SignatureType> receiver = receiverResult.toList();
        return NormalResult.signature(CollectionSupport.mapToStream(receiver, sig -> wrap(sig, context)));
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
