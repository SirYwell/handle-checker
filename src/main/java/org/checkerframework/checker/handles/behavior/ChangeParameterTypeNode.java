package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.checkerframework.checker.handles.behavior.NodeSupport.anyVoid;

public record ChangeParameterTypeNode(SignatureNode receiver, IntNode index, ClassNode newType)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        List<SignatureType> receiver = receiver().evaluate(context).toList();
        List<IntType> index = index().evaluate(context).toList();
        List<ClassType> newType = newType().evaluate(context).toList();
        if (context.failIfAnyUnknown(receiver, index, newType)) {
            return Stream.empty();
        }
        if (anyVoid(newType, context)) {
            context.checker().reportError(context.tree(), "methodtype.parameter.void");
            return Stream.empty();
        }
        Stream.Builder<SignatureType> result = Stream.builder();
        for (SignatureType sigType : receiver) {
            for (IntType idx : index) {
                if (sigType.parameterTypes().size() <= idx.value() || idx.value() < 0) {
                    context.checker().reportError(context.tree(), "methodtype.parameter.index", idx.value());
                    return Stream.empty();
                }
                final ArrayList<ClassType> params = new ArrayList<>(sigType.parameterTypes());
                for (ClassType nt : newType) {
                    params.set(idx.value(), nt);
                    result.add(new SignatureType(List.copyOf(params), sigType.returnType()));
                }
            }
        }
        return result.build();
    }
}
