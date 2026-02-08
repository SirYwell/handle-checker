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
import java.util.stream.Stream;

public record NormalResult<T extends Type>(Class<T> type, Stream<T> values) implements EvaluationResult<T> {

    public static NormalResult<SignatureType> signature(Stream<SignatureType> values) {
        return new NormalResult<>(SignatureType.class, values);
    }

    public static NormalResult<AccessorType> accessor(Stream<AccessorType> values) {
        return new NormalResult<>(AccessorType.class, values);
    }

    public static NormalResult<DescriptorType> descriptor(Stream<DescriptorType> values) {
        return new NormalResult<>(DescriptorType.class, values);
    }

    public static NormalResult<LayoutType> layout(Stream<LayoutType> values) {
        return new NormalResult<>(LayoutType.class, values);
    }

    public static NormalResult<PathElementType> pathElement(Stream<PathElementType> values) {
        return new NormalResult<>(PathElementType.class, values);
    }

    public static NormalResult<BooleanType> bool(Stream<BooleanType> values) {
        return new NormalResult<>(BooleanType.class, values);
    }

    public static NormalResult<ClassType> class_(Stream<ClassType> values) {
        return new NormalResult<>(ClassType.class, values);
    }

    public static NormalResult<IntType> int_(Stream<IntType> values) {
        return new NormalResult<>(IntType.class, values);
    }

    public static NormalResult<LongType> long_(Stream<LongType> values) {
        return new NormalResult<>(LongType.class, values);
    }

    public static NormalResult<StringType> string(Stream<StringType> values) {
        return new NormalResult<>(StringType.class, values);
    }

    @Override
    public List<T> toList() {
        return values().toList();
    }

    @Override
    public EvaluationResult<T> map(UnaryOperator<T> mapper) {
        return new NormalResult<>(type(), values().map(mapper));
    }

    @Override
    public EvaluationResult<T> and(EvaluationResult<T> other) {
        if (other instanceof NormalResult<T>(Class<T> t, Stream<T> v)) {
            return new NormalResult<>(t, Stream.concat(values(), v));
        }
        return other;
    }
}
