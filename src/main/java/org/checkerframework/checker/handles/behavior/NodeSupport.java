package org.checkerframework.checker.handles.behavior;

import java.util.List;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Types;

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

    /// [Effectively Identical](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/invoke/MethodHandles.html#effid)
    static boolean effectivelyIdentical(final List<ClassType> a, final List<ClassType> b, final Types types) {
        if (a.size() > b.size()) {
            return false;
        }
        for (int i = 0; i < a.size(); i++) {
            ClassType ca = a.get(i);
            ClassType cb = b.get(i);
            if (!types.isSameType(ca.type(), cb.type())) {
                return false;
            }
        }
        return true;
    }

    static boolean identical(final List<ClassType> a, final List<ClassType> b, final Types types) {
        if (a.size() != b.size()) {
            return false;
        }
        return effectivelyIdentical(a, b, types);
    }
}
