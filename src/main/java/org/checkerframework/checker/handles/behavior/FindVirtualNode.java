package org.checkerframework.checker.handles.behavior;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.type.StringType;

/// Note: Does not deal with potential Lookup visibility constraints.
public record FindVirtualNode(ClassNode owner, StringNode methodName, SignatureNode methodType)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final List<ClassType> owners = owner().evaluate(context).toList();
        final List<StringType> methodNames = methodName().evaluate(context).toList();
        if (owners.isEmpty() || methodNames.isEmpty()) {
            // just assume the method exists
            return findWithReceiver(owners, methodType(), context);
        }
        // TODO recognize varargs methods
        return findWithReceiver(owners, methodType(), context);
    }

    static Stream<SignatureType> findWithReceiver(final List<ClassType> owners, final SignatureNode methodType,
                                                  final EvaluationContext context) {
        return methodType.evaluate(context)
            .mapMulti((sig, collector) -> {
                for (final ClassType owner : owners) {
                    ArrayList<ClassType> params = new ArrayList<>(sig.parameterTypes());
                    params.addFirst(owner);
                    collector.accept(new SignatureType(params, sig.returnType()));
                }
            });

    }
}
