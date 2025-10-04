package org.checkerframework.checker.handles.behavior;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import javax.lang.model.util.Types;

import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;

public record InsertArgumentsNode(SignatureNode target, IntNode pos, List<ClassType> staticArgumentTypes)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final SignatureType[] target = target().evaluate(context).toArray(SignatureType[]::new);
        final int[] pos = pos().evaluate(context).mapToInt(IntType::value).toArray();
        final Types types = context.processingEnv().getTypeUtils();
        final Stream.Builder<SignatureType> result = Stream.builder();
        for (final SignatureType t : target) {
            for (final int p : pos) {
                if (p < 0 || p + staticArgumentTypes.size() > t.parameterTypes().size()) {
                    context.error("methodhandles.insertarguments.pos.range");
                    return Stream.empty();
                }
                for (int i = 0; i < staticArgumentTypes.size(); i++) {
                    if (!types.isAssignable(staticArgumentTypes.get(i).type(), t.parameterTypes().get(i + p).type())) {
                        context.error("methodhandles.insertarguments.type.mismatch");
                        return Stream.empty();
                    }
                }
                final ArrayList<ClassType> newParams = new ArrayList<>(t.parameterTypes());
                newParams.subList(p, p + staticArgumentTypes.size()).clear();
                result.add(new SignatureType(newParams, t.returnType()));
            }
        }
        return result.build();
    }
}
