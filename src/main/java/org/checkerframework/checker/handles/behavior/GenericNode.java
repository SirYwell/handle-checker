package org.checkerframework.checker.handles.behavior;

import java.util.Collections;
import java.util.stream.Stream;

import javax.lang.model.type.DeclaredType;

import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.javacutil.TypesUtils;

public record GenericNode(SignatureNode receiver) implements BehaviorNode<SignatureType> {
    @Override
    public void apply(final EvaluationContext context) {
        final Stream<SignatureType> stream = evaluate(context);
        replaceSignature(context, stream);
    }

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final DeclaredType objectTypeMirror = TypesUtils.getObjectTypeMirror(context.processingEnv());
        final ClassType classType = new ClassType(objectTypeMirror);
        return receiver().evaluate(context)
            .map(sig -> new SignatureType(Collections.nCopies(sig.parameterTypes().size(), classType), classType));
    }
}
