package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.IntType;
import de.sirywell.handlechecker.type.SignatureType;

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
