package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.DescriptorType;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.util.CollectionSupport;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Collections;
import java.util.List;

///  @param newReturnLayout `null` means dropReturnLayout
public record ChangeReturnLayoutNode(
    BehaviorNode<DescriptorType> receiver,
    @Nullable BehaviorNode<LayoutType> newReturnLayout
) implements BehaviorNode<DescriptorType> {

    @Override
    public EvaluationResult<DescriptorType> evaluate(final EvaluationContext context) {
        EvaluationResult<DescriptorType> receiverResult = receiver().evaluate(context);
        List<LayoutType> newReturnLayout;
        if (receiverResult instanceof IllegalResult<DescriptorType>) {
            return IllegalResult.DESCRIPTOR;
        }
        if (newReturnLayout() != null) {
            EvaluationResult<LayoutType> newReturnLayoutResult = newReturnLayout().evaluate(context);
            if (newReturnLayoutResult instanceof IllegalResult) {
                return IllegalResult.DESCRIPTOR;
            }
            if (newReturnLayoutResult instanceof UnknownResult<LayoutType>) {
                // no proof of padding layout absence
                context.error("functiondescriptor.return.padding");
                return IllegalResult.DESCRIPTOR;
            }
            newReturnLayout = newReturnLayoutResult.toList();
        } else {
            newReturnLayout = Collections.singletonList(null);
        }
        if (receiverResult instanceof UnknownResult<DescriptorType>) {
            // overapproximation: all function descriptors rather than only those with a return layouts from here
            return UnknownResult.DESCRIPTOR;
        }
        List<DescriptorType> receiver = receiverResult.toList();
        for (LayoutType layoutType : newReturnLayout) {
            if (layoutType instanceof LayoutType.PaddingLayoutType) {
                context.error("functiondescriptor.return.padding");
                return IllegalResult.DESCRIPTOR;
            }
        }
        return NormalResult.descriptor(
            CollectionSupport.crossProduct(
                receiver,
                newReturnLayout,
                (desc, nrl) -> new DescriptorType(nrl, desc.argumentLayouts())
            )
        );
    }
}
