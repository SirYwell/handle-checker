package org.checkerframework.checker.handles.behavior;

import java.util.List;

import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.framework.type.AnnotatedTypeMirror;

public record ClassNode(List<ClassType> types) {
}
