package org.checkerframework.checker.handles.behavior;

import java.util.List;
import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;

import com.sun.source.tree.Tree;
import org.checkerframework.checker.compilermsgs.qual.CompilerMessageKey;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.signature.qual.FullyQualifiedName;
import org.checkerframework.common.basetype.BaseTypeChecker;
import org.checkerframework.framework.qual.QualifierArgument;
import org.checkerframework.framework.type.AnnotatedTypeFactory;
import org.checkerframework.framework.type.AnnotatedTypeMirror;

public record EvaluationContext(
    AnnotatedTypeFactory typeFactory,
    AnnotatedTypeMirror annotations,
    Tree tree
) {

    public ProcessingEnvironment processingEnv() {
        return this.typeFactory.getProcessingEnv();
    }

    public BaseTypeChecker checker() {
        return this.typeFactory().getChecker();
    }

    public void error(@CompilerMessageKey String messageKey, Object... args) {
        checker().reportError(tree(), messageKey, args);
    }

    public SignatureType baseSignature() {
        final TypeMirror voidType = processingEnv().getTypeUtils().getNoType(TypeKind.VOID);
        return new SignatureType(List.of(), new ClassType(voidType));
    }

    public TypeMirror voidType() {
        return processingEnv().getTypeUtils().getNoType(TypeKind.VOID);
    }

    public TypeMirror booleanType() {
        return processingEnv().getTypeUtils().getPrimitiveType(TypeKind.BOOLEAN);
    }

    public ClassType getTypeByName(final @FullyQualifiedName String fqName) {
        return new ClassType(processingEnv().getElementUtils().getTypeElement(fqName).asType());
    }
}
