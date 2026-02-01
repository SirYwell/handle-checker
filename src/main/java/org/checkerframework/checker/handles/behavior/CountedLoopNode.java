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

public record CountedLoopNode(SignatureNode start, SignatureNode end, @Nullable SignatureNode init, SignatureNode body)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        List<SignatureType> body = body().evaluate(context).toList();
        List<SignatureType> start = start().evaluate(context).toList();
        List<SignatureType> end = end().evaluate(context).toList();
        if (context.failIfAnyUnknown(start, end, body)) {
            return Stream.empty();
        }
        List<SignatureType> init = init() == null ? null : init().evaluate(context).toList();
        if (init != null && context.failIfAnyUnknown(init)) {
            return Stream.empty();
        }
        List<SignatureType> result = new ArrayList<>();
        Types types = context.processingEnv().getTypeUtils();
        for (final SignatureType bs : body) {
            final ClassType ret = bs.returnType();
            boolean isVoid = ret.type().getKind() == TypeKind.VOID;
            int trailing = isVoid ? 1 : 2;
            final int bSize = bs.parameterTypes().size();
            if (bSize < trailing) {
                context.error("methodhandles.countedloop.parameters.missing");
                return Stream.empty();
            }
            if (!isVoid && !bs.parameterTypes().getFirst().isSameType(ret, types)) {
                context.error("methodhandles.countedloop.return.parameter");
                return Stream.empty();
            }
            if (bs.parameterTypes().get(trailing - 1).type().getKind() != TypeKind.INT) {
                context.error("methodhandles.countedloop.parameters.induction");
                return Stream.empty();
            }
            boolean internalFromEnd = bSize == trailing;
            for (final SignatureType es : end) {
                if (es.returnType().type().getKind() != TypeKind.INT) {
                    context.error("methodhandles.countedloop.range.type");
                    return Stream.empty();
                }
                List<ClassType> external = internalFromEnd
                    ? es.parameterTypes()
                    : bs.parameterTypes().subList(trailing, bSize);
                if (!NodeSupport.effectivelyIdentical(es.parameterTypes(), external, types)) {
                    context.error("methodhandles.countedloop.parameters.effid", "end,body");
                    return Stream.empty();
                }
                for (SignatureType is : init == null ? List.<SignatureType>of() : init) {
                    if (!NodeSupport.effectivelyIdentical(is.parameterTypes(), external, types)) {
                        context.error("methodhandles.countedloop.parameters.effid", "init");
                        return Stream.empty();
                    }
                }
                for (final SignatureType ss : start) {
                    if (ss.returnType().type().getKind() != TypeKind.INT) {
                        context.error("methodhandles.countedloop.range.type");
                        return Stream.empty();
                    }
                    if (!NodeSupport.effectivelyIdentical(ss.parameterTypes(), external, types)) {
                        context.error("methodhandles.countedloop.parameters.effid", "start");
                        return Stream.empty();
                    }
                }
                result.add(new SignatureType(external, bs.returnType()));
            }
        }
        return result.stream();
    }
}
