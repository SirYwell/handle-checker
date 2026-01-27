package org.checkerframework.checker.handles.context;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;

import com.sun.source.tree.Tree;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.signature.qual.FullyQualifiedName;
import org.checkerframework.framework.type.AnnotatedTypeFactory;
import org.checkerframework.framework.type.AnnotatedTypeMirror;

public record EvaluationContext(
    AnnotatedTypeFactory typeFactory,
    AnnotatedTypeMirror annotations,
    Tree tree,
    Map<@FullyQualifiedName String, ClassType> byNameCache
) implements Context {

    public EvaluationContext(AnnotatedTypeFactory typeFactory,
                             AnnotatedTypeMirror annotations,
                             Tree tree
    ) {
        this(typeFactory, annotations, tree, new HashMap<>());
    }

    public SignatureType baseSignature() {
        final TypeMirror voidType = processingEnv().getTypeUtils().getNoType(TypeKind.VOID);
        return new SignatureType(List.of(), new ClassType(voidType));
    }

    public TypeMirror voidType() {
        return processingEnv().getTypeUtils().getNoType(TypeKind.VOID);
    }

    public TypeMirror booleanType() {
        return primitiveType(TypeKind.BOOLEAN);
    }
    public TypeMirror primitiveType(TypeKind typeKind) {
        return processingEnv().getTypeUtils().getPrimitiveType(typeKind);
    }

    public TypeMirror arrayType(TypeMirror component) {
        return typeFactory().types.getArrayType(component);
    }

    public ClassType getTypeByName(final @FullyQualifiedName String fqName) {
        return byNameCache().computeIfAbsent(
            fqName,
            _ -> new ClassType(processingEnv().getElementUtils().getTypeElement(fqName).asType())
        );
    }
}
