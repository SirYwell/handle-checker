package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.CollectionSupport;
import org.checkerframework.javacutil.TypesUtils;

import javax.lang.model.type.TypeKind;
import java.util.List;

public record EraseNode(BehaviorNode<SignatureType> receiver) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<SignatureType> receiverResult = receiver().evaluate(context);
        if (!(receiverResult instanceof NormalResult<SignatureType>)) {
            // both illegal and unknown
            return receiverResult;
        }
        List<SignatureType> receiver = receiverResult.toList();
        return NormalResult.signature(CollectionSupport.mapToStream(receiver, sig -> erase(sig, context)));
    }

    private SignatureType erase(final SignatureType sig, final EvaluationContext context) {
        return new SignatureType(erase(sig.parameterTypes(), context), erase(sig.returnType(), context));
    }

    private List<ClassType> erase(final List<ClassType> classes, final EvaluationContext context) {
        return classes.stream().map(clazz -> erase(clazz, context)).toList();
    }

    private ClassType erase(final ClassType clazz, final EvaluationContext context) {
        if (clazz.type().getKind().isPrimitive() || clazz.type().getKind() == TypeKind.VOID) {
            return clazz;
        }
        return new ClassType(TypesUtils.getObjectTypeMirror(context.processingEnv()));
    }
}
