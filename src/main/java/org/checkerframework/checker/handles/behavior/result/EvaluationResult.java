package org.checkerframework.checker.handles.behavior.result;

import org.checkerframework.checker.handles.type.Type;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.List;
import java.util.function.UnaryOperator;

public sealed interface EvaluationResult<T extends Type> permits IllegalResult, UnknownResult, NormalResult {

    /// Considers `null` to be not illegal.
    static boolean anyIllegal(@Nullable EvaluationResult<?>... results) {
        for (EvaluationResult<?> result : results) {
            if (result instanceof IllegalResult<?>) {
                return true;
            }
        }
        return false;
    }

    static boolean anyIllegal(List<? extends EvaluationResult<?>> results) {
        return anyIllegal(results.toArray(EvaluationResult[]::new));
    }

    /// Considers `null` to be not unknown.
    static boolean anyUnknown(@Nullable EvaluationResult<?>... results) {
        for (EvaluationResult<?> result : results) {
            if (result instanceof UnknownResult<?>) {
                return true;
            }
        }
        return false;
    }

    static boolean anyUnknown(List<? extends EvaluationResult<?>> results) {
        return anyUnknown(results.toArray(EvaluationResult[]::new));
    }

    List<T> toList();
    Class<T> type();
    EvaluationResult<T> map(UnaryOperator<T> mapper);
    EvaluationResult<T> and(EvaluationResult<T> other);
}
