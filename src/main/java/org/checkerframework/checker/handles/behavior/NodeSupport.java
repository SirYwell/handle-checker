package org.checkerframework.checker.handles.behavior;

import java.util.List;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;

import org.checkerframework.checker.handles.type.ClassType;

enum NodeSupport {
    ;

    static boolean anyVoid(final List<ClassNode> classNodes, final EvaluationContext context) {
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
}
