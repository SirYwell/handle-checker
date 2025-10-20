package org.checkerframework.checker.handles.behavior;

import java.nio.ByteBuffer;
import java.util.stream.Stream;
import javax.lang.model.util.Types;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;

public record ByteBufferViewVarHandleNode(ClassNode classNode) implements AccessorNode {

    @Override
    public Stream<AccessorType> evaluate(EvaluationContext context) {
        final Types types = context.processingEnv().getTypeUtils();
        ClassType byteBufferType = context.getTypeByName(ByteBuffer.class.getCanonicalName());
        return ByteArrayViewVarHandleNode.byteStorageView(context, types, classNode(), byteBufferType);
    }
}
