package org.checkerframework.checker.handles.context;

import com.sun.source.tree.Tree;
import org.checkerframework.checker.handles.HandleAnnotatedTypeFactory;

public record ParseContext(
    HandleAnnotatedTypeFactory typeFactory,
    Tree tree
) implements Context {
}
