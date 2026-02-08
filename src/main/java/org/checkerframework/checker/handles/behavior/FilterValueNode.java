package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import javax.lang.model.util.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public record FilterValueNode(
    BehaviorNode<AccessorType> target,
    BehaviorNode<SignatureType> toTarget,
    BehaviorNode<SignatureType> fromTarget
) implements BehaviorNode<AccessorType> {

    @Override
    public EvaluationResult<AccessorType> evaluate(final EvaluationContext context) {
        EvaluationResult<AccessorType> targetResult = target().evaluate(context);
        EvaluationResult<SignatureType> toTargetResult = toTarget().evaluate(context);
        EvaluationResult<SignatureType> fromTargetResult = fromTarget().evaluate(context);
        if (EvaluationResult.anyIllegal(targetResult, toTargetResult, fromTargetResult)) {
            return IllegalResult.ACCESSOR;
        }
        if (EvaluationResult.anyUnknown(targetResult, toTargetResult, fromTargetResult)) {
            context.error("methodhandles.filtervalue.variable.type.mismatch");
            return IllegalResult.ACCESSOR;
        }
        List<AccessorType> target = targetResult.toList();
        List<SignatureType> toTarget = toTargetResult.toList();
        List<SignatureType> fromTarget = fromTargetResult.toList();
        Types types = context.checker().getTypeUtils();
        Stream.Builder<AccessorType> result = Stream.builder();
        for (final AccessorType t : target) {
            final ClassType variableType = t.variableType();
            for (final SignatureType tt : toTarget) {
                if (tt.parameterTypes().isEmpty() || !variableType.isSameType(tt.returnType(), types)) {
                    context.error("methodhandles.filtervalue.variable.type.mismatch");
                    return IllegalResult.ACCESSOR;
                }
                for (final SignatureType ft : fromTarget) {
                    if (ft.parameterTypes().size() != tt.parameterTypes().size()) {
                        context.error("methodhandles.filtervalue.parameter.count.mismatch");
                        return IllegalResult.ACCESSOR;
                    }
                    if (!variableType.isSameType(ft.parameterTypes().getLast(), types)) {
                        context.error("methodhandles.filtervalue.variable.type.mismatch");
                        return IllegalResult.ACCESSOR;
                    }
                    if (!ft.returnType().isSameType(tt.parameterTypes().getLast(), types)) {
                        context.error("methodhandles.filtervalue.variable.type.mismatch");
                        return IllegalResult.ACCESSOR;
                    }
                    for (int i = 0; i < ft.parameterTypes().size() - 1; i++) {
                        if (!tt.parameterTypes().get(i).isSameType(ft.parameterTypes().get(i), types)) {
                            context.error("methodhandles.filtervalue.parameter.type.mismatch");
                            return IllegalResult.ACCESSOR;
                        }
                    }
                    final List<ClassType> classTypes = new ArrayList<>(t.coordinateTypes());
                    classTypes.addAll(tt.parameterTypes().subList(0, tt.parameterTypes().size() - 1));
                    result.add(new AccessorType(classTypes, ft.returnType(), false));
                }
            }
        }
        return NormalResult.accessor(result.build());
    }
}
