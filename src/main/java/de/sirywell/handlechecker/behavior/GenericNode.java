package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.SignatureType;
import de.sirywell.handlechecker.util.CollectionSupport;
import org.checkerframework.javacutil.TypesUtils;

import javax.lang.model.type.DeclaredType;
import java.util.Collections;
import java.util.List;

public record GenericNode(BehaviorNode<SignatureType> receiver) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<SignatureType> receiverResult = receiver().evaluate(context);
        if (!(receiverResult instanceof NormalResult<SignatureType>)) {
            // works for any receiver -> unknown is fine
            return receiverResult;
        }
        List<SignatureType> receiver = receiverResult.toList();
        final DeclaredType objectTypeMirror = TypesUtils.getObjectTypeMirror(context.processingEnv());
        final ClassType classType = new ClassType(objectTypeMirror);
        return NormalResult.signature(
            CollectionSupport.mapToStream(
                receiver,
                sig -> new SignatureType(Collections.nCopies(sig.parameterTypes().size(), classType), classType)
            )
        );
    }
}
