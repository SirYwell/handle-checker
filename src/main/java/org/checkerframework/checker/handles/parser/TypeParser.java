package org.checkerframework.checker.handles.parser;

import java.util.Objects;
import javax.lang.model.type.TypeMirror;

import com.sun.source.util.TreePath;
import org.checkerframework.checker.handles.behavior.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.dataflow.expression.ClassName;
import org.checkerframework.dataflow.expression.JavaExpression;
import org.checkerframework.framework.util.JavaExpressionParseUtil;
import org.checkerframework.javacutil.TreePathUtil;
import org.checkerframework.javacutil.TreeUtils;

public enum TypeParser implements Parser<ClassType> {
    INSTANCE;

    @Override
    public ClassType parse(final String value, final EvaluationContext context) {
        TreePath path = context.typeFactory().getVisitorTreePath();
        if (path == null) {
            path = context.typeFactory().getPath(context.tree());
        }
        return parse(value, context, path);
    }

    @Override
    public ClassType parse(final Lexer lexer, final EvaluationContext context) {
        throw new UnsupportedOperationException("todo");
    }

    private ClassType parse(final String value, final EvaluationContext context, final TreePath path) {
        return new ClassType(parseType(value, path, context));
    }

    private TypeMirror enclosingType(final TreePath path) {
        return TreeUtils.elementFromDeclaration(Objects.requireNonNull(TreePathUtil.enclosingClass(path))).asType();
    }

    private TypeMirror parseType(final String r, final TreePath path,
                                 final EvaluationContext context) {
        try {
            final JavaExpression parse =
                JavaExpressionParseUtil.parse(r + ".class", enclosingType(path), null, null, path,
                    context.checker().getPathToCompilationUnit(),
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
