package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.SignatureType;

import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;
import java.util.ArrayList;
import java.util.List;

public record FilterReturnValueNode(
    BehaviorNode<SignatureType> target,
    BehaviorNode<SignatureType> filter
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<SignatureType> targetResult = target().evaluate(context);
        EvaluationResult<SignatureType> filterResult = filter().evaluate(context);
        if (EvaluationResult.anyIllegal(targetResult, filterResult)) {
            return IllegalResult.SIGNATURE;
        }
        if (EvaluationResult.anyUnknown(targetResult, filterResult)) {
            context.error("methodhandles.filterreturnvalue.type.mismatch");
            return IllegalResult.SIGNATURE;
        }
        var target = targetResult.toList();
        var filter = filterResult.toList();
        Types types = context.processingEnv().getTypeUtils();
        List<SignatureType> result = new ArrayList<>();
        for (SignatureType f : filter) {
            if (f.parameterTypes().size() > 1) {
                context.error("methodhandles.filterreturnvalue.parameter.count");
                return IllegalResult.SIGNATURE;
            }
            for (SignatureType t : target) {
                SignatureType fresh = new SignatureType(t.parameterTypes(), f.returnType());
                if (f.parameterTypes().isEmpty()) {
                    if (t.returnType().type().getKind() != TypeKind.VOID) {
                        context.error("methodhandles.filterreturnvalue.noarg");
                        return IllegalResult.SIGNATURE;
                    }
                    result.add(fresh);
                    continue;
                }
                if (!t.returnType().isSameType(f.parameterTypes().getFirst(), types)) {
                    context.error("methodhandles.filterreturnvalue.type.mismatch");
                    return IllegalResult.SIGNATURE;
                }
                result.add(fresh);
            }
        }
        return NormalResult.signature(result.stream());
    }
}
