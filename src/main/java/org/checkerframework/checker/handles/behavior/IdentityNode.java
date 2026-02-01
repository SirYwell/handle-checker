package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import javax.lang.model.type.TypeKind;
import java.util.List;
import java.util.stream.Stream;

public record IdentityNode(ClassNode classNode) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        SignatureType[] types = new SignatureType[classNode.types().size()];
        List<ClassType> classTypes = classNode.types();
        if (context.failIfAnyUnknown(classTypes)) {
            return Stream.empty();
        }
        for (int i = 0; i < classTypes.size(); i++) {
            final ClassType type = classTypes.get(i);
            if (type.type().getKind() == TypeKind.VOID) {
                context.error("methodhandles.identity.void");
                return Stream.empty();
            }
            types[i] = new SignatureType(List.of(type), type);
        }
        return Stream.of(types);
    }

}
