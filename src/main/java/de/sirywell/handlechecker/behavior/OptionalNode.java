package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.Type;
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
