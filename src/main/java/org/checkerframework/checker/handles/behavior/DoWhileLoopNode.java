package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;
import java.util.ArrayList;
import java.util.List;

public record DoWhileLoopNode(
    BehaviorNode<SignatureType> init,
    BehaviorNode<SignatureType> body,
    BehaviorNode<SignatureType> pred
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<SignatureType> initResult = init().evaluate(context);
        EvaluationResult<SignatureType> bodyResult = body().evaluate(context);
        EvaluationResult<SignatureType> predResult = pred().evaluate(context);
        if (EvaluationResult.anyIllegal(initResult, bodyResult, predResult)) {
            return IllegalResult.SIGNATURE;
        }
        if (EvaluationResult.anyUnknown(initResult, bodyResult, predResult)) {
            context.error("methodhandles.dowhileloop.parameters.effid", "init");
            return IllegalResult.SIGNATURE;
        }
        List<SignatureType> init = initResult.toList();
        List<SignatureType> body = bodyResult.toList();
        List<SignatureType> pred = predResult.toList();
        List<SignatureType> result = new ArrayList<>();
        final Types types = context.processingEnv().getTypeUtils();
        for (final SignatureType bs : body) {
            final ClassType ret = bs.returnType();
            boolean isVoid = ret.type().getKind() == TypeKind.VOID;
            int trailing = isVoid ? 0 : 1;
            final int bSize = bs.parameterTypes().size();
            if (bSize < trailing) {
                context.error("methodhandles.countedloop.parameters.missing");
                return IllegalResult.SIGNATURE;
            }
            if (!isVoid && !bs.parameterTypes().getFirst().isSameType(ret, types)) {
                context.error("methodhandles.countedloop.return.parameter");
                return IllegalResult.SIGNATURE;
            }
            List<ClassType> internal = bs.parameterTypes();
            List<ClassType> external = bs.parameterTypes().subList(trailing, bSize);
            for (SignatureType is : init == null ? List.<SignatureType>of() : init) {
                if (!NodeSupport.effectivelyIdentical(is.parameterTypes(), external, types)) {
                    context.error("methodhandles.countedloop.parameters.effid", "init");
                    return IllegalResult.SIGNATURE;
                }
            }
            for (final SignatureType ps : pred) {
                if (ps.returnType().type().getKind() != TypeKind.BOOLEAN) {
                    context.error("methodhandles.countedloop.pred.type");
                    return IllegalResult.SIGNATURE;
                }
                if (!NodeSupport.effectivelyIdentical(ps.parameterTypes(), internal, types)) {
                    context.error("methodhandles.countedloop.parameters.effid", "start");
                    return IllegalResult.SIGNATURE;
                }
            }
            result.add(new SignatureType(external, bs.returnType()));
        }
        return NormalResult.signature(result.stream());
    }
}
