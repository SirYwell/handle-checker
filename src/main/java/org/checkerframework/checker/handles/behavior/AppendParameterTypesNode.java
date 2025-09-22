package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;

import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;

import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

public record AppendParameterTypesNode(SignatureNode signatureNode, List<ClassNode> parameterTypes)
    implements BehaviorNode<SignatureType> {
    @Override
    public void apply(final EvaluationContext context) {
        final String[] array = evaluate(context).map(SignatureType::toString).toArray(String[]::new);
        replaceSignature(context, array);
    }

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        if (anyVoid(parameterTypes(), context)) {
            context.checker().reportError(context.tree(), "methodtype.parameter.void");
            return Stream.empty();
        }
        Stream<SignatureType> stream = signatureNode().signatures().stream();
        for (final ClassNode parameterType : parameterTypes()) {
            stream = stream.flatMap(signature -> appendParameterType(signature, parameterType));
        }
        return stream;
    }

    private boolean anyVoid(final List<ClassNode> classNodes, final EvaluationContext context) {
        final TypeMirror voidType = context.processingEnv().getTypeUtils().getNoType(TypeKind.VOID);
        for (final ClassNode classNode : classNodes) {
            for (final ClassType type : classNode.types()) {
                if (type.type().equals(voidType)) {
                    return true;
                }
            }
        }
        return false;
    }

    static Stream<SignatureType> appendParameterType(final SignatureType signature, final ClassNode parameterType) {
        return parameterType.types().stream().map(signature::appendParameterType);
    }
}
