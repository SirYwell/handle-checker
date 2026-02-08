package de.sirywell.handlechecker.behavior.result;

import de.sirywell.handlechecker.type.AccessorType;
import de.sirywell.handlechecker.type.BooleanType;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.DescriptorType;
import de.sirywell.handlechecker.type.IntType;
import de.sirywell.handlechecker.type.LayoutType;
import de.sirywell.handlechecker.type.LongType;
import de.sirywell.handlechecker.type.PathElementType;
import de.sirywell.handlechecker.type.SignatureType;
import de.sirywell.handlechecker.type.StringType;
import de.sirywell.handlechecker.type.Type;

import java.util.List;
import java.util.function.UnaryOperator;

public record IllegalResult<T extends Type>(Class<T> type) implements EvaluationResult<T> {
    public static final IllegalResult<SignatureType> SIGNATURE = new IllegalResult<>(SignatureType.class);
    public static final IllegalResult<AccessorType> ACCESSOR = new IllegalResult<>(AccessorType.class);
    public static final IllegalResult<DescriptorType> DESCRIPTOR = new IllegalResult<>(DescriptorType.class);
    public static final IllegalResult<LayoutType> LAYOUT = new IllegalResult<>(LayoutType.class);
    public static final IllegalResult<PathElementType> PATH_ELEMENT = new IllegalResult<>(PathElementType.class);
    public static final IllegalResult<ClassType> CLASS = new IllegalResult<>(ClassType.class);
    public static final IllegalResult<IntType> INT = new IllegalResult<>(IntType.class);
    public static final IllegalResult<LongType> LONG = new IllegalResult<>(LongType.class);
    public static final IllegalResult<BooleanType> BOOL = new IllegalResult<>(BooleanType.class);
    public static final IllegalResult<StringType> STRING = new IllegalResult<>(StringType.class);

    @Override
    public List<T> toList() {
        return List.of();
    }

    @Override
    public EvaluationResult<T> map(UnaryOperator<T> mapper) {
        return this;
    }

    @Override
    public EvaluationResult<T> and(EvaluationResult<T> other) {
        return this;
    }
}
