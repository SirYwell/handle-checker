package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;
import java.util.List;
import java.util.stream.Stream;

public record InvokeExactNode(SignatureNode receiver, List<ClassType> staticArgumentTypes, ClassType staticReturnType,
                              boolean warnIfUnknownReceiver, boolean nullToVoid)
    implements BehaviorNode<ClassType> {
    @Override
    public void apply(final EvaluationContext context) {
        evaluate(context);
    }

    @Override
    public Stream<ClassType> evaluate(final EvaluationContext context) {
        final List<SignatureType> signatures = receiver().evaluate(context).toList();
        if (signatures.isEmpty()) {
            if (warnIfUnknownReceiver()) {
                context.error("methodhandles.invokeexact.unknown.target");
            }
            return Stream.empty();
        }
        final Types typeUtils = context.processingEnv().getTypeUtils();
        for (final SignatureType signature : signatures) {
            final List<ClassType> parameterTypes = signature.parameterTypes();
            final int size = parameterTypes.size();
            if (size != staticArgumentTypes().size()) {
                context.error("methodhandles.invokeexact.parameter.count", size, staticArgumentTypes().size());
                return Stream.empty();
            }
            for (int i = 0; i < size; i++) {
                ClassType staticType = staticArgumentTypes().get(i);
                if (nullToVoid() && staticType.type().getKind() == TypeKind.NULL) {
                    staticType = context.getTypeByName("java.lang.Void");
                }
                if (!parameterTypes.get(i).isSameType(staticType, typeUtils)) {
                    context.error("methodhandles.invokeexact.parameter.type", i, parameterTypes.get(i), staticType);
                    return Stream.empty();
                }
            }
            if (!signature.returnType().isSameType(staticReturnType(), typeUtils)) {
                context.error("methodhandles.invokeexact.return.type", signature.returnType(), staticReturnType());
                return Stream.empty();
            }
        }
        return Stream.of(staticReturnType());
    }
}
