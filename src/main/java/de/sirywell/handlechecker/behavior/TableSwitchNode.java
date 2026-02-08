package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.SignatureType;
import de.sirywell.handlechecker.util.CollectionSupport;

import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;
import java.util.List;

public record TableSwitchNode(BehaviorNode<SignatureType> fallback, List<BehaviorNode<SignatureType>> targets)
    implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<SignatureType> fallbackResult = fallback().evaluate(context);
        List<EvaluationResult<SignatureType>> targetsResults = CollectionSupport.map(
            targets(),
            t -> t.evaluate(context)
        );
        if (EvaluationResult.anyIllegal(fallbackResult) || EvaluationResult.anyIllegal(targetsResults)) {
            return IllegalResult.SIGNATURE;
        }
        if (targetsResults.isEmpty()) {
            context.error("methodhandles.tableswitch.no.targets");
            return IllegalResult.SIGNATURE;
        }
        if (EvaluationResult.anyUnknown(fallbackResult) || EvaluationResult.anyUnknown(targetsResults)) {
            context.error("methodhandles.tableswitch.leading.int.parameter");
            return IllegalResult.SIGNATURE;
        }
        List<SignatureType> fallback = fallbackResult.toList();
        List<List<SignatureType>> targets = CollectionSupport.map(targetsResults, EvaluationResult::toList);
        Types types = context.processingEnv().getTypeUtils();
        for (final SignatureType f : fallback) {
            if (f.parameterTypes().isEmpty() || f.parameterTypes().getFirst().type().getKind() != TypeKind.INT) {
                context.error("methodhandles.tableswitch.leading.int.parameter");
                return IllegalResult.SIGNATURE;
            }
            for (final List<SignatureType> ts : targets) {
                for (final SignatureType t : ts) {
                    if (!NodeSupport.identical(t.parameterTypes(), f.parameterTypes(), types)) {
                        context.error("methodhandles.tableswitch.parameters.mismatch");
                        return IllegalResult.SIGNATURE;
                    }
                    if (!t.returnType().isSameType(f.returnType(), types)) {
                        context.error("methodhandles.tableswitch.return.mismatch");
                    }
                }
            }
        }
        // we can reuse this directly (we cannot because of Stream)
        return NormalResult.signature(fallback.stream());
    }
}
