package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.BooleanType;
import de.sirywell.handlechecker.type.SignatureType;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public record WithVarargsNode(
    BehaviorNode<SignatureType> receiver,
    BehaviorNode<BooleanType> makeVarargs
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<SignatureType> receiverResult = receiver().evaluate(context);
        EvaluationResult<BooleanType> makeVarargsResult = makeVarargs().evaluate(context);
        if (EvaluationResult.anyIllegal(receiverResult, makeVarargsResult)) {
            return IllegalResult.SIGNATURE;
        }
        List<BooleanType> makeVarargs = makeVarargsResult instanceof UnknownResult
            ? List.of(BooleanType.values()) // use full set
            : makeVarargsResult.toList();
        if (receiverResult instanceof UnknownResult<SignatureType>) {
            if (makeVarargs.contains(BooleanType.TRUE)) {
                context.error("methodhandles.withvarargs.noarg");
                return IllegalResult.SIGNATURE;
            }
            // withVarargs(false) never throws
            return UnknownResult.SIGNATURE;
        }
        List<SignatureType> signature = receiverResult.toList();
        Stream.Builder<SignatureType> result = Stream.builder();
        for (BooleanType make : makeVarargs) {
            for (SignatureType sig : signature) {
                if (make.value() == sig.variadic()) {
                    result.add(sig);
                } else if (make.value()) {
                    if (sig.parameterTypes().isEmpty()) {
                        context.error("methodhandles.withvarargs.noarg");
                        return IllegalResult.SIGNATURE;
                    }
                    if (!AsVarargsCollectorNode.asVarargsCollector(context, sig, sig.parameterTypes().getLast(), result)) {
                        return IllegalResult.SIGNATURE;
                    }
                } else {
                    result.add(new SignatureType(new ArrayList<>(sig.parameterTypes()), sig.returnType()));
                }
            }
        }
        return NormalResult.signature(result.build());
    }
}
