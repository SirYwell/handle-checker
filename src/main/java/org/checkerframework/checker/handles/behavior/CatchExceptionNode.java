package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import javax.lang.model.type.TypeMirror;
import java.util.List;
import java.util.stream.Stream;

public record CatchExceptionNode(SignatureNode target, ClassNode exceptionType, SignatureNode handler)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final List<SignatureType> targetSignatures = target().evaluate(context).toList();
        final List<SignatureType> handlerSignatures = handler().evaluate(context).toList();
        if (context.failIfAnyUnknown(targetSignatures, handlerSignatures, exceptionType().types())) {
            return Stream.empty();
        }
        if (targetSignatures.size() != 1 || handlerSignatures.size() != 1
            || !targetSignatures.getFirst().returnType().equals(handlerSignatures.getFirst().returnType())) {
            context.checker().reportError(context.tree(), "methodhandles.catchexception.returntype");
            return Stream.of();
        }
        for (final SignatureType handlerSignature : handlerSignatures) {
            if (isInvalidHandlerSignature(handlerSignature, context)) {
                context.checker().reportError(context.tree(), "methodhandles.catchexception.leadingexception");
                return Stream.empty();
            }
            for (final SignatureType targetSignature : targetSignatures) {
                final List<ClassType> leadingSame =
                    handlerSignature.parameterTypes().subList(1, handlerSignature.parameterTypes().size());
                if (leadingSame.size() > targetSignature.parameterTypes().size()) {
                    context.checker().reportError(context.tree(), "methodhandles.catchexception.mismatch");
                    return Stream.of();
                }
                if (!targetSignature.parameterTypes().subList(0, leadingSame.size()).equals(leadingSame)) {
                    context.checker().reportError(context.tree(), "methodhandles.catchexception.mismatch");
                    return Stream.of();
                }
            }
        }
        return target().evaluate(context);
    }

    private boolean isInvalidHandlerSignature(final SignatureType handlerSignature, final EvaluationContext context) {
        if (handlerSignature.parameterTypes().isEmpty()) {
            return true;
        }
        final TypeMirror exType = handlerSignature.parameterTypes().getFirst().type();
        for (final ClassType type : exceptionType().types()) {
            if (!context.processingEnv().getTypeUtils().isSubtype(type.type(), exType)) {
                return true;
            }
        }
        return false;
    }
}
