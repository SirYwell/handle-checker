package org.checkerframework.checker.handles.behavior;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

public record CountedLoopNode(SignatureNode start, SignatureNode end, SignatureNode init, SignatureNode body)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final Types types = context.processingEnv().getTypeUtils();
        final SignatureType[] body = body().evaluate(context).toArray(SignatureType[]::new);
        final SignatureType[] start = start().evaluate(context).toArray(SignatureType[]::new);
        final SignatureType[] end = end().evaluate(context).toArray(SignatureType[]::new);
        final SignatureType[] init = init().evaluate(context).toArray(SignatureType[]::new);
        List<SignatureType> result = new ArrayList<>();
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
                for (final SignatureType is : init) {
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
