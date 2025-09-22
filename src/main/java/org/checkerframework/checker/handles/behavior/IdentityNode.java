package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

public record IdentityNode(ClassNode classNode) implements BehaviorNode<SignatureType> {
    @Override
    public void apply(final EvaluationContext context) {
        final Stream<SignatureType> signatures = evaluate(context);
        replaceSignature(context, signatures.map(SignatureType::toString).toArray(String[]::new));
    }

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        SignatureType[] types = new SignatureType[classNode.types().size()];
        List<ClassType> classTypes = classNode.types();
        for (int i = 0; i < classTypes.size(); i++) {
            final ClassType type = classTypes.get(i);
            types[i] = new SignatureType(List.of(type), type);
        }
        return Stream.of(types);
    }

}
