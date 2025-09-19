package org.checkerframework.checker.handles.parser;

import javax.lang.model.type.TypeMirror;

import com.sun.source.tree.ExpressionTree;
import com.sun.source.util.TreePath;
import org.checkerframework.checker.handles.behavior.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.dataflow.expression.ClassName;
import org.checkerframework.dataflow.expression.JavaExpression;
import org.checkerframework.framework.util.JavaExpressionParseUtil;
import org.checkerframework.javacutil.ElementUtils;
import org.checkerframework.javacutil.TreeUtils;

public enum TypeParser implements Parser<ClassType> {
    INSTANCE;

    @Override
    public ClassType parse(final String value, final EvaluationContext context) {
        final TreePath compilationUnit = context.checker().getPathToCompilationUnit();
        final TreePath path = TreePath.getPath(compilationUnit, context.expressionTree());
        return new ClassType(parseType(value, enclosingType(context.expressionTree()), path, compilationUnit, context));
    }

    private TypeMirror enclosingType(final ExpressionTree tree) {
        return ElementUtils.enclosingTypeElement(TreeUtils.elementFromUse(tree)).asType();
    }

    private TypeMirror parseType(final String r, final TypeMirror enclosingType, final TreePath path,
                                 final TreePath pathToCompilationUnit, final EvaluationContext context) {
        try {
            final JavaExpression parse =
                JavaExpressionParseUtil.parse(r + ".class", enclosingType, null, null, path,
                    pathToCompilationUnit,
                    context.processingEnv());
            if (!(parse instanceof ClassName cn)) {
                throw new RuntimeException("Expected ClassName, got " + parse.getClass().getSimpleName());
            }
            return cn.getType();
        } catch (JavaExpressionParseUtil.JavaExpressionParseException e) {
            throw new RuntimeException(e);
        }
    }
}
