package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.CollectionSupport;
import org.checkerframework.javacutil.TypesUtils;

import javax.lang.model.type.DeclaredType;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public record GenericNode(SignatureNode receiver) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        List<SignatureType> receiver = receiver().evaluate(context).toList();
        if (context.failIfAnyEmpty(receiver)) {
            return Stream.empty();
        }
        final DeclaredType objectTypeMirror = TypesUtils.getObjectTypeMirror(context.processingEnv());
        final ClassType classType = new ClassType(objectTypeMirror);
        return CollectionSupport.mapToStream(
            receiver,
            sig -> new SignatureType(Collections.nCopies(sig.parameterTypes().size(), classType), classType)
        );
    }
}
