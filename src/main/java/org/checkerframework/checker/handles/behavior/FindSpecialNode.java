package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.type.StringType;

import java.util.List;
import java.util.stream.Stream;

/// Note: Does not deal with potential Lookup visibility constraints.
public record FindSpecialNode(ClassNode owner, StringNode methodName, SignatureNode methodType, ClassNode specialCaller)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final List<ClassType> specialCallers = specialCaller().evaluate(context).toList();
        final List<StringType> methodNames = methodName().evaluate(context).toList();
        if (specialCallers.isEmpty() || methodNames.isEmpty()) {
            // just assume the method exists
            return FindVirtualNode.findWithReceiver(specialCallers, methodType(), context);
        }
        // TODO recognize varargs methods
        return FindVirtualNode.findWithReceiver(specialCallers, methodType(), context);
    }
}
