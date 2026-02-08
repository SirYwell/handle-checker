package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;

import java.nio.ByteBuffer;

public record ByteBufferViewVarHandleNode(BehaviorNode<ClassType> arrayType) implements BehaviorNode<AccessorType> {

    @Override
    public EvaluationResult<AccessorType> evaluate(EvaluationContext context) {
        ClassType byteBufferType = context.getTypeByName(ByteBuffer.class.getCanonicalName());
        return ByteArrayViewVarHandleNode.byteStorageView(context, arrayType(), byteBufferType);
    }
}
