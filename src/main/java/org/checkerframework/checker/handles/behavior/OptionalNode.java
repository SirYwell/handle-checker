package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.Type;
import org.checkerframework.framework.type.AnnotatedTypeMirror;

import java.util.List;

public record OptionalNode<T extends Type>(BehaviorNode<T> type) implements BehaviorNode<T> {
    @Override
    public void apply(final EvaluationContext context) {
        EvaluationContext c = adaptContext(context);
        type().apply(c);
    }

    @Override
    public EvaluationResult<T> evaluate(final EvaluationContext context) {
        EvaluationContext c = adaptContext(context);
        return type().evaluate(c);
    }

    private static EvaluationContext adaptContext(EvaluationContext context) {
        if (context.annotations() instanceof AnnotatedTypeMirror.AnnotatedDeclaredType declType) {
            AnnotatedTypeMirror typeArg = declType.getTypeArguments().getFirst().deepCopy();
            declType.setTypeArguments(List.of(typeArg));
            return new EvaluationContext(context.typeFactory(), typeArg, context.tree());
        }
        throw new UnsupportedOperationException("unexpected annotation type mirror: " + context);
    }
}
