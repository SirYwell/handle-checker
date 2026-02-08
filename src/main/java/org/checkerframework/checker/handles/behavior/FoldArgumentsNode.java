package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;

import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public record FoldArgumentsNode(
    BehaviorNode<SignatureType> target,
    BehaviorNode<IntType> pos,
    BehaviorNode<SignatureType> combiner
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<SignatureType> targetResult = target().evaluate(context);
        EvaluationResult<SignatureType> combinerResult = combiner().evaluate(context);
        EvaluationResult<IntType> posResult = pos().evaluate(context);
        if (EvaluationResult.anyIllegal(targetResult, combinerResult, posResult)) {
            return IllegalResult.SIGNATURE;
        }
        if (EvaluationResult.anyUnknown(targetResult, combinerResult, posResult)) {
            // no proof of anything being in bounds
            context.error("methodhandles.foldarguments.pos.outofbounds");
            return IllegalResult.SIGNATURE;
        }
        // now safe to extract values
        List<SignatureType> target = targetResult.toList();
        List<SignatureType> combiner = combinerResult.toList();
        List<IntType> pos = posResult.toList();
        Types types = context.processingEnv().getTypeUtils();
        Stream.Builder<SignatureType> result = Stream.builder();
        for (IntType p : pos) {
            if (p.value() < 0) {
                context.error("methodhandles.foldarguments.pos.negative");
                return IllegalResult.SIGNATURE;
            }
            for (final SignatureType t : target) {
                for (final SignatureType c : combiner) {
                    final boolean isVoid = c.returnType().type().getKind() == TypeKind.VOID;
                    int l = p.value() + c.parameterTypes().size();
                    if (l > t.parameterTypes().size() || (!isVoid && l >= t.parameterTypes().size())) {
                        context.error("methodhandles.foldarguments.pos.outofbounds");
                        return IllegalResult.SIGNATURE;
                    }
                    List<ClassType> newTypes = new ArrayList<>(t.parameterTypes());
                    if (!isVoid) {
                        final ClassType expectedReturnType = newTypes.get(p.value());
                        if (!expectedReturnType.isSameType(c.returnType(), types)) {
                            context.error("methodhandles.foldarguments.type.return");
                            return IllegalResult.SIGNATURE;
                        }
                        newTypes.remove(p.value());
                    }
                    int i = 0;
                    for (final ClassType classType : newTypes.subList(p.value(), p.value() + c.parameterTypes().size())) {
                        if (!classType.isSameType(c.parameterTypes().get(i), types)) {
                            context.error("methodhandles.foldarguments.type.parameter");
                            return IllegalResult.SIGNATURE;
                        }
                        i++;
                    }
                    result.add(new SignatureType(newTypes, t.returnType()));
                }
            }
        }
        return NormalResult.signature(result.build());
    }
}
