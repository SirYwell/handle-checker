package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.SignatureType;

import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public record FilterReturnValueNode(SignatureNode target, SignatureNode filter) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final var filter = filter().evaluate(context).toList();
        final var target = target().evaluate(context).toList();
        if (context.failIfAnyUnknown(target, filter)) {
            return Stream.empty();
        }
        final Types types = context.processingEnv().getTypeUtils();
        final List<SignatureType> result = new ArrayList<>();
        for (final SignatureType f : filter) {
            if (f.parameterTypes().size() > 1) {
                context.error("methodhandles.filterreturnvalue.parameter.count");
                return Stream.empty();
            }
            for (final SignatureType t : target) {
                final SignatureType fresh = new SignatureType(t.parameterTypes(), f.returnType());
                if (f.parameterTypes().isEmpty()) {
                    if (t.returnType().type().getKind() != TypeKind.VOID) {
                        context.error("methodhandles.filterreturnvalue.noarg");
                        return Stream.empty();
                    }
                    result.add(fresh);
                    continue;
                }
                if (!t.returnType().isSameType(f.parameterTypes().getFirst(), types)) {
                    context.error("methodhandles.filterreturnvalue.type.mismatch");
                    return Stream.empty();
                }
                result.add(fresh);
            }
        }
        return result.stream();
    }
}
