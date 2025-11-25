package org.checkerframework.checker.handles.context;

import com.sun.source.tree.Tree;
import org.checkerframework.checker.handles.HandleAnnotatedTypeFactory;
import org.checkerframework.framework.type.AnnotatedTypeFactory;

public record ParseContext(
    AnnotatedTypeFactory typeFactory,
    Tree tree
) implements Context {
}
