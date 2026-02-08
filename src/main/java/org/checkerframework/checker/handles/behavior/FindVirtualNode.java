package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.type.StringType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import java.util.List;
import java.util.stream.Stream;

/// Note: Does not deal with potential Lookup visibility constraints.
public record FindVirtualNode(
    BehaviorNode<ClassType> owner,
    BehaviorNode<StringType> methodName,
    BehaviorNode<SignatureType> methodType

) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(EvaluationContext context) {
        EvaluationResult<ClassType> ownerResult = owner().evaluate(context);
        EvaluationResult<StringType> methodNameResult = methodName().evaluate(context);
        EvaluationResult<SignatureType> methodTypeResult = methodType().evaluate(context);

        if (EvaluationResult.anyIllegal(ownerResult, methodNameResult, methodTypeResult)) {
            return IllegalResult.SIGNATURE;
        }
        if (ownerResult instanceof UnknownResult<ClassType>) {
            // no proof of type being a reference type
            context.error("methodhandles.findmethod.owner.reference");
            return IllegalResult.SIGNATURE;
        }
        if (methodTypeResult instanceof UnknownResult<SignatureType>) {
            // assume that any method might be found
            return UnknownResult.SIGNATURE;
        }
        // do not further validate/constrain names
        List<ClassType> owners = ownerResult.toList();
        List<SignatureType> methodType = methodTypeResult.toList();
        if (!NodeSupport.allReference(owners)) {
            context.error("methodhandles.findmethod.owner.reference");
            return IllegalResult.SIGNATURE;
        }
        // TODO recognize varargs methods
        Stream.Builder<SignatureType> res = Stream.builder();
        for (SignatureType sig : methodType) {
            for (ClassType owner1 : owners) {
                res.add(new SignatureType(CollectionSupport.prepend(sig.parameterTypes(), owner1), sig.returnType()));
            }
        }
        return NormalResult.signature(res.build());
    }

}
