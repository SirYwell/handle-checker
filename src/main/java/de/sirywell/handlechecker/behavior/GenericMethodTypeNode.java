package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.BooleanType;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.IntType;
import de.sirywell.handlechecker.type.SignatureType;
import de.sirywell.handlechecker.util.CollectionSupport;
import org.checkerframework.javacutil.TypesUtils;

import javax.lang.model.type.ArrayType;
import javax.lang.model.type.DeclaredType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record GenericMethodTypeNode(
    BehaviorNode<IntType> paramCount,
    BehaviorNode<BooleanType> finalArray
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<IntType> paramCountResult = paramCount().evaluate(context);
        EvaluationResult<BooleanType> finalArrayResult = finalArray().evaluate(context);
        if (EvaluationResult.anyIllegal(paramCountResult, finalArrayResult)) {
            return IllegalResult.SIGNATURE;
        }
        if (paramCountResult instanceof UnknownResult<IntType>) {
            context.error("methodtype.genericmethodtype.count.outofbounds");
            return IllegalResult.SIGNATURE;
        }
        List<BooleanType> finalArray;
        if (finalArrayResult instanceof UnknownResult<BooleanType>) {
            // actually known as the set is finite
            finalArray = List.of(BooleanType.values());
        } else {
            finalArray = finalArrayResult.toList();
        }
        List<IntType> paramCount = paramCountResult.toList();
        DeclaredType objectTypeMirror = TypesUtils.getObjectTypeMirror(context.processingEnv());
        ArrayType arrayObjectType =
            TypesUtils.createArrayType(objectTypeMirror, context.processingEnv().getTypeUtils());
        ClassType objectType = new ClassType(objectTypeMirror);
        final ClassType arrayType = new ClassType(arrayObjectType);
        if (CollectionSupport.any(paramCount, it -> it.value() < 0)) {
            context.error("methodtype.genericmethodtype.count.outofbounds");
            return IllegalResult.SIGNATURE;
        }
        return NormalResult.signature(
            CollectionSupport.crossProduct(
                paramCount,
                finalArray,
                (it, bt) -> createGeneric(it, bt, objectType, arrayType)
            )
        );
    }

    private SignatureType createGeneric(final IntType it, final BooleanType bt, final ClassType objectType,
                                        final ClassType arrayType) {
        List<ClassType> parameterTypes = new ArrayList<>(Collections.nCopies(it.value(), objectType));
        if (bt == BooleanType.TRUE) {
            parameterTypes.add(arrayType);
        }
        return new SignatureType(parameterTypes, objectType);
    }
}
