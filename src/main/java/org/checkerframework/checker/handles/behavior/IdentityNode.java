package org.checkerframework.checker.handles.behavior;

import java.util.List;

import org.checkerframework.checker.handles.type.ClassType;

public record IdentityNode(ClassNode classNode) implements BehaviorNode {
    @Override
    public void evaluate(final EvaluationContext context) {
        String[] types = new String[classNode.types().size()];
        List<ClassType> classTypes = classNode.types();
        for (int i = 0; i < classTypes.size(); i++) {
            final ClassType type = classTypes.get(i);
            types[i] = "(" + type.type() + ")" + type.type();
        }
        replaceSignature(context, types);
    }

}
