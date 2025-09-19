package org.checkerframework.checker.handles.type;

import javax.lang.model.type.TypeMirror;

public record ClassType(TypeMirror type) implements Type {
}
