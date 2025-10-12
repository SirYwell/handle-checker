package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;

import javax.lang.model.util.Types;

import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.type.StringType;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.javacutil.TypesUtils;

public record FindStaticNode(ClassNode owner, StringNode methodName, SignatureNode methodType) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final List<ClassType> owners = owner().evaluate(context).toList();
        final List<StringType> methodNames = methodName().evaluate(context).toList();
        if (owners.isEmpty() || methodNames.isEmpty()) {
            // just assume the method exists
            return methodType().evaluate(context);
        }
        final Types types = context.checker().getTypeUtils();
        final List<SignatureType> methodTypes = methodType().evaluate(context).toList();
        // TODO recognize varargs methods
        return methodType().evaluate(context);
    }
}
