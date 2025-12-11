package org.checkerframework.checker.handles;

import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.type.TypeMirror;

import com.sun.source.tree.AnnotationTree;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Tree;
import org.checkerframework.checker.handles.context.ParseContext;
import org.checkerframework.checker.handles.qual.Interpretable;
import org.checkerframework.checker.handles.qual.Signature;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.AnnotationSupport;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.common.basetype.BaseTypeChecker;
import org.checkerframework.common.basetype.BaseTypeVisitor;
import org.checkerframework.framework.type.AnnotatedTypeMirror;
import org.checkerframework.javacutil.AnnotationUtils;
import org.checkerframework.javacutil.TreePathUtil;
import org.checkerframework.javacutil.TreeUtils;
import org.checkerframework.javacutil.TypesUtils;

public class HandleVisitor extends BaseTypeVisitor<HandleAnnotatedTypeFactory> {
    public HandleVisitor(final BaseTypeChecker checker) {
        super(checker);
    }

    protected HandleVisitor(final BaseTypeChecker checker,
                            @Nullable final HandleAnnotatedTypeFactory typeFactory) {
        super(checker, typeFactory);
    }

    @Override
    protected boolean validateType(final Tree tree, final AnnotatedTypeMirror type) {
        if (!super.validateType(tree, type)) {
            return false;
        }
        final AnnotationMirror annotation = type.getAnnotationInHierarchy(atypeFactory.unknownHandle);
        if (annotation == null) {
            return true;
        }
        if (atypeFactory.areSameByClass(annotation, Signature.class)) {
            TypeMirror underlying = type.getUnderlyingType();
            return switch (TypesUtils.binaryName(underlying)) {
                case "java.lang.invoke.MethodType" -> {
                    final boolean noVarargs = AnnotationSupport
                        .extractSignature(annotation, new ParseContext(getTypeFactory(), tree))
                        .noneMatch(SignatureType::variadic);
                    if (!noVarargs) {
                        checker.reportError(tree, "methodtype.varargs");
                    }
                    yield noVarargs;
                }
                case "java.lang.invoke.MethodHandle" -> true;
                default -> false;
            };
        }
        return true;
    }

    @Override
    public Void visitAnnotation(AnnotationTree tree, Void p) {
        AnnotationMirror annotationMirror = TreeUtils.annotationFromAnnotationTree(tree);
        if (AnnotationUtils.areSameByName(annotationMirror, Interpretable.class.getName())) {
            MethodTree methodTree = TreePathUtil.enclosingMethod(getCurrentPath());
            ClassTree classTree = TreePathUtil.enclosingClass(getCurrentPath());
            getTypeFactory().interpretableCache.store(methodTree, classTree, this.root);
        }
        return super.visitAnnotation(tree, p);
    }
}
