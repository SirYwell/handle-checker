package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Types;
import java.util.List;

public record CatchExceptionNode(
    BehaviorNode<SignatureType> target,
    BehaviorNode<ClassType> exceptionType,
    BehaviorNode<SignatureType> handler
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<SignatureType> targetResult = target().evaluate(context);
        EvaluationResult<ClassType> exceptionTypeResult = exceptionType().evaluate(context);
        EvaluationResult<SignatureType> handlerResult = handler().evaluate(context);
        if (EvaluationResult.anyIllegal(targetResult, handlerResult, exceptionTypeResult)) {
            return IllegalResult.SIGNATURE;
        }
        if (targetResult instanceof UnknownResult || handlerResult instanceof UnknownResult) {
            context.error("methodhandles.catchexception.mismatch");
            return IllegalResult.SIGNATURE;
        }
        if (exceptionTypeResult instanceof UnknownResult<ClassType>) {
            context.error("methodhandles.catchexception.exception.incompatible");
            return IllegalResult.SIGNATURE;
        }
        Types types = context.typeFactory().types;
        List<SignatureType> target = targetResult.toList();
        List<ClassType> exceptionType = exceptionTypeResult.toList();
        List<SignatureType> handler = handlerResult.toList();
        for (SignatureType h : handler) {
            if (isInvalidHandlerSignature(h, exceptionType, context)) {
                context.error("methodhandles.catchexception.leadingexception");
                return IllegalResult.SIGNATURE;
            }
            for (SignatureType t : target) {
                if (!h.returnType().isSameType(t.returnType(), types)) {
                    context.error("methodhandles.catchexception.returntype");
                    return IllegalResult.SIGNATURE;
                }
                // TODO fix comparison?
                List<ClassType> leadingSame = h.parameterTypes().subList(1, h.parameterTypes().size());
                if (leadingSame.size() > t.parameterTypes().size()) {
                    context.checker().reportError(context.tree(), "methodhandles.catchexception.mismatch");
                    return IllegalResult.SIGNATURE;
                }
                if (!t.parameterTypes().subList(0, leadingSame.size()).equals(leadingSame)) {
                    context.checker().reportError(context.tree(), "methodhandles.catchexception.mismatch");
                    return IllegalResult.SIGNATURE;
                }
            }
        }
        return NormalResult.signature(target.stream());
    }

    private boolean isInvalidHandlerSignature(
        SignatureType handler,
        List<ClassType> exceptionType,
        EvaluationContext context
    ) {
        if (handler.parameterTypes().isEmpty()) {
            return true;
        }
        TypeMirror exType = handler.parameterTypes().getFirst().type();
        for (ClassType type : exceptionType) {
            if (!context.processingEnv().getTypeUtils().isSubtype(type.type(), exType)) {
                return true;
            }
        }
        return false;
    }
}
