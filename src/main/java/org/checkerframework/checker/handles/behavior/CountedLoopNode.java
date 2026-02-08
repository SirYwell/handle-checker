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

public record CountedLoopNode(
    BehaviorNode<SignatureType> start,
    BehaviorNode<SignatureType> end,
    BehaviorNode<SignatureType> init,
    BehaviorNode<SignatureType> body
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<SignatureType> startResult = start().evaluate(context);
        EvaluationResult<SignatureType> endResult = end().evaluate(context);
        EvaluationResult<SignatureType> initResult = init().evaluate(context);
        EvaluationResult<SignatureType> bodyResult = body().evaluate(context);
        if (EvaluationResult.anyIllegal(startResult, endResult, initResult, bodyResult)) {
            return IllegalResult.SIGNATURE;
        }
        if (EvaluationResult.anyUnknown(startResult, endResult, initResult, bodyResult)) {
            context.error("methodhandles.countedloop.parameters.effid");
            return IllegalResult.SIGNATURE;
        }

        List<SignatureType> start = startResult.toList();
        List<SignatureType> end = endResult.toList();
        List<SignatureType> init = initResult.toList();
        List<SignatureType> body = bodyResult.toList();

        List<SignatureType> result = new ArrayList<>();
        Types types = context.processingEnv().getTypeUtils();
        for (final SignatureType bs : body) {
            final ClassType ret = bs.returnType();
            boolean isVoid = ret.type().getKind() == TypeKind.VOID;
            int trailing = isVoid ? 1 : 2;
            final int bSize = bs.parameterTypes().size();
            if (bSize < trailing) {
                context.error("methodhandles.countedloop.parameters.missing");
                return IllegalResult.SIGNATURE;
            }
            if (!isVoid && !bs.parameterTypes().getFirst().isSameType(ret, types)) {
                context.error("methodhandles.countedloop.return.parameter");
                return IllegalResult.SIGNATURE;
            }
            if (bs.parameterTypes().get(trailing - 1).type().getKind() != TypeKind.INT) {
                context.error("methodhandles.countedloop.parameters.induction");
                return IllegalResult.SIGNATURE;
            }
            boolean internalFromEnd = bSize == trailing;
            for (final SignatureType es : end) {
                if (es.returnType().type().getKind() != TypeKind.INT) {
                    context.error("methodhandles.countedloop.range.type");
                    return IllegalResult.SIGNATURE;
                }
                List<ClassType> external = internalFromEnd
                    ? es.parameterTypes()
                    : bs.parameterTypes().subList(trailing, bSize);
                if (!NodeSupport.effectivelyIdentical(es.parameterTypes(), external, types)) {
                    context.error("methodhandles.countedloop.parameters.effid", "end,body");
                    return IllegalResult.SIGNATURE;
                }
                for (SignatureType is : init == null ? List.<SignatureType>of() : init) {
                    if (!NodeSupport.effectivelyIdentical(is.parameterTypes(), external, types)) {
                        context.error("methodhandles.countedloop.parameters.effid", "init");
                        return IllegalResult.SIGNATURE;
                    }
                }
                for (final SignatureType ss : start) {
                    if (ss.returnType().type().getKind() != TypeKind.INT) {
                        context.error("methodhandles.countedloop.range.type");
                        return IllegalResult.SIGNATURE;
                    }
                    if (!NodeSupport.effectivelyIdentical(ss.parameterTypes(), external, types)) {
                        context.error("methodhandles.countedloop.parameters.effid", "start");
                        return IllegalResult.SIGNATURE;
                    }
                }
                result.add(new SignatureType(external, bs.returnType()));
            }
        }
        return NormalResult.signature(result.stream());
    }
}
