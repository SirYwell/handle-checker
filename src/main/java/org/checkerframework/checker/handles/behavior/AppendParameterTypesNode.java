package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import static org.checkerframework.checker.handles.behavior.NodeSupport.anyVoid;

public record AppendParameterTypesNode(SignatureNode signatureNode, List<ClassNode> parameterTypes)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        if (anyVoid(parameterTypes(), context)) {
            context.checker().reportError(context.tree(), "methodtype.parameter.void");
            return Stream.empty();
        }
        Stream<SignatureType> stream = signatureNode().evaluate(context);
        return new AppendClassTypeEvaluator<>(parameterTypes(), SignatureType::appendParameterType).evaluate(stream);
    }


    record AppendClassTypeEvaluator<T>(List<ClassNode> classNodes, BiFunction<T, ClassType, T> appender) {

        Stream<T> evaluate(Stream<T> stream) {
            for (final ClassNode parameterType : classNodes()) {
                stream = stream.flatMap(signature -> appendParameterType(signature, parameterType));
            }
            return stream;
        }

        Stream<T> appendParameterType(final T signature, final ClassNode parameterType) {
            return parameterType.types().stream().map(sigLike -> appender().apply(signature, sigLike));
        }
    }
}
