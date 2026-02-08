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
