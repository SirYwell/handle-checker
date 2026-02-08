package de.sirywell.handlechecker.context;

import com.sun.source.tree.Tree;
import org.checkerframework.framework.type.AnnotatedTypeFactory;

public record ParseContext(
    AnnotatedTypeFactory typeFactory,
    Tree tree
) implements Context {
}
