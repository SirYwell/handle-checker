package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.DescriptorType;
import de.sirywell.handlechecker.type.LayoutType;
import de.sirywell.handlechecker.util.CollectionSupport;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

/// @param resLayout `null` indicates `ofVoid` call
public record FunctionDescriptorOfNode(
    @Nullable BehaviorNode<LayoutType> resLayout,
    List<BehaviorNode<LayoutType>> argLayouts
) implements BehaviorNode<DescriptorType> {

    @Override
    public EvaluationResult<DescriptorType> evaluate(EvaluationContext context) {
        List<EvaluationResult<LayoutType>> argLayoutsResults = CollectionSupport.map(
            argLayouts(),
            l -> l.evaluate(context)
        );
        EvaluationResult<LayoutType> resLayoutResult = resLayout() != null ? resLayout().evaluate(context) : null;
        if (EvaluationResult.anyIllegal(argLayoutsResults) || resLayoutResult instanceof IllegalResult<LayoutType>) {
            return IllegalResult.DESCRIPTOR;
        }
        if (EvaluationResult.anyUnknown(argLayoutsResults) || resLayoutResult instanceof UnknownResult<LayoutType>) {
            context.error("functiondescriptor.return.padding");
            return IllegalResult.DESCRIPTOR;
        }
        // intentional null in list, be careful
        List<LayoutType> resLayout = resLayoutResult == null
            ? Collections.singletonList(null)
            : resLayoutResult.toList();
        Stream<DescriptorType> result = Stream.empty();
        for (LayoutType res : resLayout) {
            if (res instanceof LayoutType.PaddingLayoutType) {
                context.error("functiondescriptor.return.padding");
                return IllegalResult.DESCRIPTOR;
            }
            var tmpNode = new NormalNode<>(DescriptorType.class, List.of(new DescriptorType(res, List.of())));
            EvaluationResult<DescriptorType> part = new AppendArgumentLayoutsNode(tmpNode, argLayouts()).evaluate(context);
            if (!(part instanceof NormalResult<DescriptorType>(_, var values))) {
                return part;
            }
            result = Stream.concat(result, values);
        }
        return NormalResult.descriptor(result);
    }
}
