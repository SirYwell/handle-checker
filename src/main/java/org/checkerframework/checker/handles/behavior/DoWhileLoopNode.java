package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.nullness.qual.Nullable;

import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public record DoWhileLoopNode(@Nullable SignatureNode init, SignatureNode body, SignatureNode pred)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        List<SignatureType> body = body().evaluate(context).toList();
        List<SignatureType> pred = pred().evaluate(context).toList();
        if (context.failIfAnyUnknown(body, pred)) {
            return Stream.empty();
        }
        List<SignatureType> init = init() == null ? null : init().evaluate(context).toList();
        if (init != null && context.failIfAnyUnknown(init)) {
            return Stream.empty();
        }
        List<SignatureType> result = new ArrayList<>();
        final Types types = context.processingEnv().getTypeUtils();
        for (final SignatureType bs : body) {
            final ClassType ret = bs.returnType();
            boolean isVoid = ret.type().getKind() == TypeKind.VOID;
            int trailing = isVoid ? 0 : 1;
            final int bSize = bs.parameterTypes().size();
            if (bSize < trailing) {
                context.error("methodhandles.countedloop.parameters.missing");
                return Stream.empty();
            }
            if (!isVoid && !bs.parameterTypes().getFirst().isSameType(ret, types)) {
                context.error("methodhandles.countedloop.return.parameter");
                return Stream.empty();
            }
            List<ClassType> internal = bs.parameterTypes();
            List<ClassType> external = bs.parameterTypes().subList(trailing, bSize);
            for (SignatureType is : init == null ? List.<SignatureType>of() : init) {
                if (!NodeSupport.effectivelyIdentical(is.parameterTypes(), external, types)) {
                    context.error("methodhandles.countedloop.parameters.effid", "init");
                    return Stream.empty();
                }
            }
            for (final SignatureType ps : pred) {
                if (ps.returnType().type().getKind() != TypeKind.BOOLEAN) {
                    context.error("methodhandles.countedloop.pred.type");
                    return Stream.empty();
                }
                if (!NodeSupport.effectivelyIdentical(ps.parameterTypes(), internal, types)) {
                    context.error("methodhandles.countedloop.parameters.effid", "start");
                    return Stream.empty();
                }
            }
            result.add(new SignatureType(external, bs.returnType()));
        }
        return result.stream();
    }
}
