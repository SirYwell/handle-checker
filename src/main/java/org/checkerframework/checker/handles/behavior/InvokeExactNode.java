package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.type.ClassType;

public record InvokeExactNode(SignatureNode receiver, List<ClassType> staticArgumentTypes, ClassType staticReturnType)
    implements BehaviorNode<ClassType> {
    @Override
    public void apply(final EvaluationContext context) {

    }

    @Override
    public Stream<ClassType> evaluate(final EvaluationContext context) {
        if (receiver().evaluate(context).allMatch(signatureType -> {
            final List<ClassType> parameterTypes = signatureType.parameterTypes();
            final int size = parameterTypes.size();
            if (size != staticArgumentTypes().size()) {
                return false;
            }
            for (int i = 0; i < size; i++) {
                if (!parameterTypes.get(i).equals(staticArgumentTypes().get(i))) {
                    return false;
                }
            }
            return signatureType.returnType().equals(staticReturnType());
        })) {
            // TODO inspection
            return Stream.empty();
        }
        return Stream.of(staticReturnType());
    }
}
