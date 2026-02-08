package org.checkerframework.checker.handles.behavior.result;

import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.BooleanType;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.DescriptorType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.LongType;
import org.checkerframework.checker.handles.type.PathElementType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.type.StringType;
import org.checkerframework.checker.handles.type.Type;

import java.util.List;
import java.util.function.UnaryOperator;

public record UnknownResult<T extends Type>(Class<T> type) implements EvaluationResult<T> {

    public static final UnknownResult<SignatureType> SIGNATURE = new UnknownResult<>(SignatureType.class);
    public static final UnknownResult<AccessorType> ACCESSOR = new UnknownResult<>(AccessorType.class);
    public static final UnknownResult<DescriptorType> DESCRIPTOR = new UnknownResult<>(DescriptorType.class);
    public static final UnknownResult<LayoutType> LAYOUT = new UnknownResult<>(LayoutType.class);
    public static final UnknownResult<PathElementType> PATH_ELEMENT = new UnknownResult<>(PathElementType.class);
    public static final UnknownResult<ClassType> CLASS = new UnknownResult<>(ClassType.class);
    public static final UnknownResult<IntType> INT = new UnknownResult<>(IntType.class);
    public static final UnknownResult<LongType> LONG = new UnknownResult<>(LongType.class);
    public static final UnknownResult<BooleanType> BOOL = new UnknownResult<>(BooleanType.class);
    public static final UnknownResult<StringType> STRING = new UnknownResult<>(StringType.class);

    @Override
    public List<T> toList() {
        throw new IllegalStateException("unknown result is infinite");
    }

    @Override
    public EvaluationResult<T> map(UnaryOperator<T> mapper) {
        return this;
    }

    @Override
    public EvaluationResult<T> and(EvaluationResult<T> other) {
        if (!(other instanceof IllegalResult<T>)) {
            return this;
        }
        return other;
    }
}
