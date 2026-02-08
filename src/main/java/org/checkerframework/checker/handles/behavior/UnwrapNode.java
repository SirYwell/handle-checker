package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.CollectionSupport;
import org.checkerframework.javacutil.TypesUtils;

import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;
import java.util.List;

public record UnwrapNode(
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
        return NormalResult.signature(
            CollectionSupport.mapToStream(receiver, sig -> unwrap(sig, context))
        );
    }

    private SignatureType unwrap(final SignatureType sig, final EvaluationContext context) {
        return new SignatureType(unwrap(sig.parameterTypes(), context), unwrap(sig.returnType(), context, true));
    }

    private List<ClassType> unwrap(final List<ClassType> classes, final EvaluationContext context) {
        return classes.stream().map(pt -> unwrap(pt, context, false)).toList();
    }

    private ClassType unwrap(final ClassType clazz, final EvaluationContext context, boolean atReturn) {
        final Types typeUtils = context.processingEnv().getTypeUtils();
        if (TypesUtils.isBoxedPrimitive(clazz.type())) {
            return new ClassType(typeUtils.unboxedType(clazz.type()));
        }
        final ClassType voidType = context.getTypeByName("java.lang.Void");
        if (atReturn && voidType.isSameType(clazz, typeUtils)) {
            return new ClassType(context.processingEnv().getTypeUtils().getNoType(TypeKind.VOID));
        }
        return clazz;
    }
}
