package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;
import java.util.List;
import java.util.stream.Stream;

public record IteratedLoopNode(
    BehaviorNode<SignatureType> iterator,
    BehaviorNode<SignatureType> init,
    BehaviorNode<SignatureType> body
) implements BehaviorNode<SignatureType> {
    @Override
    public EvaluationResult<SignatureType> evaluate(EvaluationContext context) {
        EvaluationResult<SignatureType> iteratorResult = iterator().evaluate(context);
        EvaluationResult<SignatureType> initResult = init().evaluate(context);
        EvaluationResult<SignatureType> bodyResult = body().evaluate(context);
        if (EvaluationResult.anyIllegal(iteratorResult, initResult, bodyResult)) {
            return IllegalResult.SIGNATURE;
        }
        if (EvaluationResult.anyUnknown(iteratorResult, initResult, bodyResult)) {
            context.error("methodhandles.iteratedloop.unknown");
            return IllegalResult.SIGNATURE;
        }
        List<SignatureType> iterator = iteratorResult.toList();
        List<SignatureType> init = initResult.toList();
        List<SignatureType> body = bodyResult.toList();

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
                    return IllegalResult.SIGNATURE;
                }
                isVoid = true;
                extendByIterator = b.parameterTypes().size() == 1;
            } else {
                if (b.parameterTypes().size() < 2) {
                    context.error("methodhandles.iteratedloop.body.parameters.missing");
                    return IllegalResult.SIGNATURE;
                }
                extendByIterator = b.parameterTypes().size() == 2;
                if (!b.parameterTypes().getFirst().isSameType(b.returnType(), types)) {
                    context.error("methodhandles.iteratedloop.ival.mismatch");
                    return IllegalResult.SIGNATURE;
                }
            }
            if (iterator != null) {
                for (SignatureType it : iterator) {
                    if (!it.returnType().isSubtype(iteratorType, types)) {
                        context.error("methodhandles.iteratedloop.iterator.returntype");
                        return IllegalResult.SIGNATURE;
                    }
                    List<ClassType> externalParameterList = b.parameterTypes()
                        .subList(isVoid ? 1 : 2, b.parameterTypes().size());
                    if (extendByIterator) {
                        externalParameterList = it.parameterTypes();
                    } else {
                        if (!NodeSupport.effectivelyIdentical(it.parameterTypes(), externalParameterList, types)) {
                            context.error("methodhandles.iteratedloop.iterator.parametertypes");
                            return IllegalResult.SIGNATURE;
                        }
                    }
                    for (SignatureType ini : init) {
                        if (!NodeSupport.effectivelyIdentical(ini.parameterTypes(), externalParameterList, types)) {
                            context.error("methodhandles.iteratedloop.init.parametertypes");
                            return IllegalResult.SIGNATURE;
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
                    return IllegalResult.SIGNATURE;
                }
                for (SignatureType ini : init) {
                    if (!NodeSupport.effectivelyIdentical(ini.parameterTypes(), externalParameterList, types)) {
                        context.error("methodhandles.iteratedloop.init.parametertypes");
                        return IllegalResult.SIGNATURE;
                    }
                }
                result.add(new SignatureType(externalParameterList, b.returnType()));
            }
        }
        return NormalResult.signature(result.build());
    }
}
