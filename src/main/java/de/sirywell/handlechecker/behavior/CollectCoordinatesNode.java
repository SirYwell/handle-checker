package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.AccessorType;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.IntType;
import de.sirywell.handlechecker.type.SignatureType;

import javax.lang.model.type.TypeKind;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public record CollectCoordinatesNode(
    BehaviorNode<AccessorType> target,
    BehaviorNode<IntType> pos,
    BehaviorNode<SignatureType> filter
) implements BehaviorNode<AccessorType> {

    @Override
    public EvaluationResult<AccessorType> evaluate(final EvaluationContext context) {
        EvaluationResult<AccessorType> targetResult = target().evaluate(context);
        EvaluationResult<IntType> posResult = pos().evaluate(context);
        EvaluationResult<SignatureType> filterResult = filter().evaluate(context);
        if (EvaluationResult.anyIllegal(targetResult, posResult, filterResult)) {
            return IllegalResult.ACCESSOR;
        }
        if (EvaluationResult.anyUnknown(targetResult, posResult, filterResult)) {
            context.error("methodhandles.collectcoordinates.type.mismatch");
            return IllegalResult.ACCESSOR;
        }
        List<AccessorType> target = targetResult.toList();
        List<IntType> pos = posResult.toList();
        List<SignatureType> filter = filterResult.toList();
        Stream.Builder<AccessorType> result = Stream.builder();
        for (AccessorType t : target) {
            for (SignatureType f : filter) {
                boolean isVoid = f.returnType().type().getKind() == TypeKind.VOID;
                for (IntType p : pos) {
                    int adjust = isVoid ? 0 : 1;
                    if (p.value() < 0 || p.value() > t.coordinateTypes().size() - adjust) {
                        context.error("methodhandles.collectcoordinates.pos");
                        return IllegalResult.ACCESSOR;
                    }
                    List<ClassType> coordinates = new ArrayList<>(t.coordinateTypes());
                    if (!isVoid) {
                        ClassType remove = coordinates.remove(p.value());
                        if (!remove.isSameType(f.returnType(), context.typeFactory().types)) {
                            context.error("methodhandles.collectcoordinates.type.mismatch");
                            return IllegalResult.ACCESSOR;
                        }
                    }
                    coordinates.addAll(p.value(), f.parameterTypes());
                    result.add(new AccessorType(coordinates, t.variableType(), false));
                }
            }
        }
        return NormalResult.accessor(result.build());
    }
}
