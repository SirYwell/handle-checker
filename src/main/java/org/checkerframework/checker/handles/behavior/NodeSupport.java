package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Types;
import java.util.List;

enum NodeSupport {
    ;

    static boolean anyVoid(final List<BehaviorNode<ClassType>> classNodes, final EvaluationContext context) {
        for (final BehaviorNode<ClassType> classNode : classNodes) {
            if (anyVoid(classNode.evaluate(context).toList(), context)) {
                return true;
            }
        }
        return false;
    }

    static boolean anyVoid(final Iterable<ClassType> types, final EvaluationContext context) {
        final TypeMirror voidType = context.voidType();
        for (final ClassType type : types) {
            if (type.type().equals(voidType)) {
                return true;
            }
        }
        return false;
    }

    static boolean allReference(Iterable<ClassType> types) {
        for (final ClassType type : types) {
            if (type.type().getKind() == TypeKind.VOID || type.type().getKind().isPrimitive()) {
                return false;
            }
        }
        return true;
    }

    static boolean anyPadding(List<List<LayoutType>> layoutTypeListList, EvaluationContext context) {
        for (List<LayoutType> ltl : layoutTypeListList) {
            if (CollectionSupport.any(ltl, t -> t instanceof LayoutType.PaddingLayoutType)) {
                return true;
            }
        }
        return false;
    }

    static boolean anyNonDeclared(final Iterable<ClassType> types) {
        for (final ClassType type : types) {
            if (type.type().getKind() != TypeKind.DECLARED) {
                return true;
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
            if (!ca.isSameType(cb, types)) {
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
