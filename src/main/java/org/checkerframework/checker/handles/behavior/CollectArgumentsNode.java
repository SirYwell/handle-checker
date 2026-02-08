package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;

import javax.lang.model.type.TypeKind;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public record CollectArgumentsNode(
    BehaviorNode<SignatureType> target,
    BehaviorNode<IntType> pos,
    BehaviorNode<SignatureType> filter
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<SignatureType> targetResult = target().evaluate(context);
        EvaluationResult<IntType> posResult = pos().evaluate(context);
        EvaluationResult<SignatureType> filterResult = filter().evaluate(context);
        if (EvaluationResult.anyIllegal(targetResult, posResult, filterResult)) {
            return IllegalResult.SIGNATURE;
        }
        if (EvaluationResult.anyUnknown(targetResult, posResult, filterResult)) {
            context.error("methodhandles.collectarguments.type.mismatch");
            return IllegalResult.SIGNATURE;
        }
        List<SignatureType> target = targetResult.toList();
        List<IntType> pos = posResult.toList();
        List<SignatureType> filter = filterResult.toList();
        Stream.Builder<SignatureType> result = Stream.builder();
        for (SignatureType t : target) {
            for (SignatureType f : filter) {
                boolean isVoid = f.returnType().type().getKind() == TypeKind.VOID;
                for (IntType p : pos) {
                    int adjust = isVoid ? 0 : 1;
                    if (p.value() < 0 || p.value() > t.parameterTypes().size() - adjust) {
                        context.error("methodhandles.collectarguments.pos");
                        return IllegalResult.SIGNATURE;
                    }
                    List<ClassType> coordinates = new ArrayList<>(t.parameterTypes());
                    if (!isVoid) {
                        ClassType remove = coordinates.remove(p.value());
                        if (!remove.isSameType(f.returnType(), context.typeFactory().types)) {
                            context.error("methodhandles.collectarguments.type.mismatch");
                            return IllegalResult.SIGNATURE;
                        }
                    }
                    coordinates.addAll(p.value(), f.parameterTypes());
                    result.add(new SignatureType(coordinates, t.returnType()));
                }
            }
        }
        return NormalResult.signature(result.build());
    }
}
