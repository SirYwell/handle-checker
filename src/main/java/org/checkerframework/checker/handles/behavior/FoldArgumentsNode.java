package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;

import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public record FoldArgumentsNode(SignatureNode target, IntNode pos, SignatureNode combiner) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        List<SignatureType> target = target().evaluate(context).toList();
        List<SignatureType> combiner = combiner().evaluate(context).toList();
        List<IntType> pos = pos().evaluate(context).toList();
        if (context.failIfAnyUnknown(target, pos, combiner)) {
            return Stream.empty();
        }
        Types types = context.processingEnv().getTypeUtils();
        Stream.Builder<SignatureType> result = Stream.builder();
        for (IntType p : pos) {
            if (p.value() < 0) {
                context.error("methodhandles.foldarguments.pos.negative");
                return Stream.empty();
            }
            for (final SignatureType t : target) {
                for (final SignatureType c : combiner) {
                    final boolean isVoid = c.returnType().type().getKind() == TypeKind.VOID;
                    int l = p.value() + c.parameterTypes().size();
                    if (l > t.parameterTypes().size() || (!isVoid && l >= t.parameterTypes().size())) {
                        context.error("methodhandles.foldarguments.pos.range");
                        return Stream.empty();
                    }
                    List<ClassType> newTypes = new ArrayList<>(t.parameterTypes());
                    if (!isVoid) {
                        final ClassType expectedReturnType = newTypes.get(p.value());
                        if (!expectedReturnType.isSameType(c.returnType(), types)) {
                            context.error("methodhandles.foldarguments.type.return");
                            return Stream.empty();
                        }
                        newTypes.remove(p.value());
                    }
                    int i = 0;
                    for (final ClassType classType : newTypes.subList(p.value(), p.value() + c.parameterTypes().size())) {
                        if (!classType.isSameType(c.parameterTypes().get(i), types)) {
                            context.error("methodhandles.foldarguments.type.parameter");
                            return Stream.empty();
                        }
                        i++;
                    }
                    result.add(new SignatureType(newTypes, t.returnType()));
                }
            }
        }
        return result.build();
    }
}
