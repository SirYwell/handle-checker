package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;
import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.SignatureType;

public record TableSwitchNode(SignatureNode fallback, List<SignatureNode> targets)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final Types types = context.processingEnv().getTypeUtils();
        final SignatureType[] fallback = fallback().evaluate(context).toArray(SignatureType[]::new);
        final SignatureType[][] target = targets().stream().
            map(t -> t.evaluate(context).toArray(SignatureType[]::new))
            .toArray(SignatureType[][]::new);
        if (target.length == 0) {
            context.error("methodhandles.tableswitch.no.targets");
            return Stream.empty();
        }
        for (final SignatureType f : fallback) {
            if (f.parameterTypes().isEmpty() || f.parameterTypes().getFirst().type().getKind() != TypeKind.INT) {
                context.error("methodhandles.tableswitch.leading.int.parameter");
                return Stream.empty();
            }
            for (final SignatureType[] ts : target) {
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
        return Stream.of(fallback);
    }
}
