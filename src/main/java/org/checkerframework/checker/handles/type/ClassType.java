package org.checkerframework.checker.handles.type;

import javax.annotation.Nullable;
import javax.lang.model.type.ArrayType;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Types;

import org.checkerframework.javacutil.TypesUtils;

public record ClassType(TypeMirror type, @Nullable Type addition) implements Type {

    public ClassType(TypeMirror type) {
        this(type, null);
    }

    @Override
    public boolean isSameType(final Type other, Types types) {
        if (!(other instanceof ClassType(TypeMirror t, Type add))) {
            return false;
        }
        if (!types.isSameType(types.erasure(type()), types.erasure(t))) {
            return false;
        }
        if (addition() == null ^ add == null) {
            return false;
        }
        return addition() == null || addition().isSameType(add, types);
    }

    /// Subtyping with conversion => assignable
    /// Also: erase before checking
    @Override
    public boolean isSubtype(final Type supertype, final Types types) {
        if (!(supertype instanceof ClassType(var t, _))) {
            return false;
        }
        return types.isAssignable(types.erasure(this.type()), types.erasure(t));
    }

    @Override
    public String toString() {
        String str;
        if (type().getKind() == TypeKind.ARRAY) {
            str = new ClassType(TypesUtils.getInnermostComponentType((ArrayType) type())) + "[]".repeat(TypesUtils.getArrayDepth(type()));
        } else if (type().getKind() != TypeKind.DECLARED) {
            str = type().toString();
        } else {
            str = TypesUtils.getQualifiedName((DeclaredType) type());
        }
        if (addition() != null) {
            str += addition();
        }
        return str;
    }
}
