package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.nullness.qual.Nullable;

import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;
import java.util.List;
import java.util.stream.Stream;

public record IteratedLoopNode(
    @Nullable SignatureNode iterator,
    @Nullable SignatureNode init,
    SignatureNode body
) implements SignatureNode {
    @Override
    public Stream<SignatureType> evaluate(EvaluationContext context) {
        List<SignatureType> iterator = evalOrNull(iterator(), context);
        List<SignatureType> init = evalOrNull(init(), context);
        List<SignatureType> body = body().evaluate(context).toList();
        if (iterator != null && context.failIfAnyUnknown(iterator)
            || init != null && context.failIfAnyUnknown(init)
            || context.failIfAnyUnknown(body)) {
            return Stream.empty();
        }
        Types types = context.typeFactory().types;
        ClassType iteratorType = context.getTypeByName("java.util.Iterator");
        ClassType iterableType = context.getTypeByName("java.lang.Iterable");
        Stream.Builder<SignatureType> result = Stream.builder();
        for (SignatureType b : body) {
            boolean isVoid = false;
            boolean extendByIterator;
            if (b.returnType().type().getKind() == TypeKind.VOID) {
                if (b.parameterTypes().isEmpty()) {
                    context.error("methodhandles.iteratedloop.body.parameters.missing");
                    return Stream.empty();
                }
                isVoid = true;
                extendByIterator = b.parameterTypes().size() == 1;
            } else {
                if (b.parameterTypes().size() < 2) {
                    context.error("methodhandles.iteratedloop.body.parameters.missing");
                    return Stream.empty();
                }
                extendByIterator = b.parameterTypes().size() == 2;
                if (!b.parameterTypes().getFirst().isSameType(b.returnType(), types)) {
                    context.error("methodhandles.iteratedloop.ival.mismatch");
                    return Stream.empty();
                }
            }
            if (iterator != null) {
                for (SignatureType it : iterator) {
                    if (!it.returnType().isSubtype(iteratorType, types)) {
                        context.error("methodhandles.iteratedloop.iterator.returntype");
                        return Stream.empty();
                    }
                    List<ClassType> externalParameterList = b.parameterTypes()
                        .subList(isVoid ? 1 : 2, b.parameterTypes().size());
                    if (extendByIterator) {
                        externalParameterList = it.parameterTypes();
                    } else {
                        if (!NodeSupport.effectivelyIdentical(it.parameterTypes(), externalParameterList, types)) {
                            context.error("methodhandles.iteratedloop.iterator.parametertypes");
                            return Stream.empty();
                        }
                    }
                    if (init != null) {
                        for (SignatureType ini : init) {
                            if (!NodeSupport.effectivelyIdentical(ini.parameterTypes(), externalParameterList, types)) {
                                context.error("methodhandles.iteratedloop.init.parametertypes");
                                return Stream.empty();
                            }
                        }
                    }
                    result.add(new SignatureType(externalParameterList, b.returnType()));
                }
            } else {
                List<ClassType> externalParameterList;
                if (extendByIterator) {
                    externalParameterList = List.of(iterableType);
                } else {
                    externalParameterList = b.parameterTypes()
                        .subList(isVoid ? 1 : 2, b.parameterTypes().size());

                }
                if (!externalParameterList.getFirst().isSubtype(iterableType, types)) {
                    context.error("methodhandles.iteratedloop.body.parametertypes");
                    return Stream.empty();
                }
                if (init != null) {
                    for (SignatureType ini : init) {
                        if (!NodeSupport.effectivelyIdentical(ini.parameterTypes(), externalParameterList, types)) {
                            context.error("methodhandles.iteratedloop.init.parametertypes");
                            return Stream.empty();
                        }
                    }
                }
                result.add(new SignatureType(externalParameterList, b.returnType()));
            }
        }
        return result.build();
    }

    private List<SignatureType> evalOrNull(@Nullable SignatureNode signature, EvaluationContext context) {
        if (signature == null) {
            return null;
        }
        return signature.evaluate(context).toList();
    }
}
