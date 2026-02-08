package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.AccessorType;
import de.sirywell.handlechecker.type.ClassType;

import java.nio.ByteBuffer;

public record ByteBufferViewVarHandleNode(BehaviorNode<ClassType> arrayType) implements BehaviorNode<AccessorType> {

    @Override
    public EvaluationResult<AccessorType> evaluate(EvaluationContext context) {
        ClassType byteBufferType = context.getTypeByName(ByteBuffer.class.getCanonicalName());
        return ByteArrayViewVarHandleNode.byteStorageView(context, arrayType(), byteBufferType);
    }
}
