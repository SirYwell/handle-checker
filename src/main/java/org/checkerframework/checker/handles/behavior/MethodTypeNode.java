package org.checkerframework.checker.handles.behavior;

import java.util.ArrayList;
import java.util.List;

import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;

import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

public record MethodTypeNode(List<ClassNode> arguments) implements BehaviorNode {
    @Override
    public void evaluate(final EvaluationContext context) {
        // TODO properly deal with multiple variants
        final ClassNode retType = arguments().getFirst();
        if (retType.types().size() != 1) {
            return;
        }
        final ClassType first = retType.types().getFirst();
        final List<ClassNode> tail = arguments().subList(1, arguments().size());
        List<ClassType> params = new ArrayList<>(tail.size());
        final TypeMirror voidType = context.processingEnv().getTypeUtils().getNoType(TypeKind.VOID);
        for (ClassNode classNode : tail) {
            if (classNode.types().size() != 1) {
                return;
            }
            if (classNode.types().getFirst().type().equals(voidType)) {
                context.checker().reportError(context.tree(), "methodtype.parameter.void");
                return;
            }
            params.add(classNode.types().getFirst());
        }
        final String arg = new SignatureType(params, first).toString();
        replaceSignature(context, new String[] {arg});
    }
}
