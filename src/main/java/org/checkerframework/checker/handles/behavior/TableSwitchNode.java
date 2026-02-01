package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.SignatureType;

import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;
import java.util.List;
import java.util.stream.Stream;

public record TableSwitchNode(SignatureNode fallback, List<SignatureNode> targets)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        List<SignatureType> fallback = fallback().evaluate(context).toList();
        List<List<SignatureType>> target = targets().stream().
            map(t -> t.evaluate(context).toList())
            .toList();
        if (target.isEmpty()) {
            context.error("methodhandles.tableswitch.no.targets");
            return Stream.empty();
        }
        if (context.failIfAnyUnknown(fallback) || context.failIfAnyUnknown(target.toArray(List[]::new))) {
            return Stream.empty();
        }
        Types types = context.processingEnv().getTypeUtils();
        for (final SignatureType f : fallback) {
            if (f.parameterTypes().isEmpty() || f.parameterTypes().getFirst().type().getKind() != TypeKind.INT) {
                context.error("methodhandles.tableswitch.leading.int.parameter");
                return Stream.empty();
            }
            for (final List<SignatureType> ts : target) {
                for (final SignatureType t : ts) {
                    if (!NodeSupport.identical(t.parameterTypes(), f.parameterTypes(), types)) {
                        context.error("methodhandles.tableswitch.parameters.mismatch");
                        return Stream.empty();
                    }
                    if (!t.returnType().isSameType(f.returnType(), types)) {
                        context.error("methodhandles.tableswitch.return.mismatch");
                    }
                }
            }
        }
        // we can reuse this directly
        return fallback.stream();
    }
}
