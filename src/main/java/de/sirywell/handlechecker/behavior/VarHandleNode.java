package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.AccessorType;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.LayoutType;
import de.sirywell.handlechecker.type.PathElementType;
import de.sirywell.handlechecker.util.CollectionSupport;
import de.sirywell.handlechecker.util.LList;
import de.sirywell.handlechecker.util.Path;

import javax.lang.model.type.TypeKind;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public record VarHandleNode(
    BehaviorNode<LayoutType> receiver,
    List<BehaviorNode<PathElementType>> elements
) implements BehaviorNode<AccessorType> {

    @Override
    public EvaluationResult<AccessorType> evaluate(EvaluationContext context) {
        EvaluationResult<LayoutType> receiverResult = receiver().evaluate(context);
        List<EvaluationResult<PathElementType>> elementsResult = CollectionSupport.map(
            elements(),
            pen -> pen.evaluate(context)
        );
        if (EvaluationResult.anyIllegal(receiverResult) || EvaluationResult.anyIllegal(elementsResult)) {
            return IllegalResult.ACCESSOR;
        }
        if (EvaluationResult.anyUnknown(receiverResult) || EvaluationResult.anyUnknown(elementsResult)) {
            context.error("layout.varhandle.selected.bigtype");
            return IllegalResult.ACCESSOR;
        }
        List<LayoutType> receiver = receiverResult.toList();
        LList<List<PathElementType>> elements = LList.of(
            CollectionSupport.map(elementsResult, EvaluationResult::toList)
        );
        Stream.Builder<AccessorType> result = Stream.builder();
        for (LayoutType r : receiver) {
            List<Path> paths = new ArrayList<>();
            if (!Path.apply(r, elements, paths::add, context)) {
                return IllegalResult.ACCESSOR;
            }
            ClassType memorySegmentType = context.getTypeByName("java.lang.foreign.MemorySegment");
            ClassType longType = new ClassType(context.primitiveType(TypeKind.LONG));
            for (Path p : paths) {
                // build backwards, then reverse
                List<ClassType> coords = new ArrayList<>();
                for (PathElementType pathElementType : p.taken()) {
                    switch (pathElementType) {
                        case PathElementType.OpenSequenceElementType.INSTANCE -> coords.add(longType);
                        case PathElementType.RangeSequenceElementType _ -> coords.add(longType);
                        default -> {
                        } //
                    }
                }
                coords.add(longType);
                coords.add(memorySegmentType);
                if (isInvalidVarHandleTarget(p.selected())) {
                    context.error("layout.varhandle.selected.bigtype");
                    return IllegalResult.ACCESSOR;
                }
                ClassType variableType = ToMethodTypeNode.carrier(p.selected(), context);
                result.add(new AccessorType(coords.reversed(), variableType, false));
            }
        }
        return NormalResult.accessor(result.build());
    }

    private boolean isInvalidVarHandleTarget(LayoutType selected) {
        return !(selected instanceof LayoutType.ValueLayoutType);
    }
}
