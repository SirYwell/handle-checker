package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import static org.checkerframework.checker.handles.behavior.NodeSupport.anyVoid;

public record AppendParameterTypesNode(SignatureNode receiver, List<ClassNode> parameterTypes)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        if (anyVoid(parameterTypes(), context)) {
            context.checker().reportError(context.tree(), "methodtype.parameter.void");
            return Stream.empty();
        }
        List<SignatureType> receiver = receiver().evaluate(context).toList();
        List<List<ClassType>> parameterTypes = CollectionSupport.map(parameterTypes(), ClassNode::types);
        if (context.failIfAnyUnknown(receiver) || context.failIfAnyUnknown(parameterTypes)) {
            return Stream.empty();
        }
        return new AppendClassTypeEvaluator<>(parameterTypes, SignatureType::appendParameterType)
            .evaluate(receiver)
            .stream();
    }


    record AppendClassTypeEvaluator<T>(List<List<ClassType>> parameterTypes, BiFunction<T, ClassType, T> appender) {

        List<T> evaluate(List<T> partial) {
            for (List<ClassType> parameterType : parameterTypes()) {
                partial = CollectionSupport.crossProduct(
                    partial,
                    parameterType,
                    (signature, paramT) -> appender().apply(signature, paramT)
                ).toList();
            }
            return partial;
        }
    }
}
