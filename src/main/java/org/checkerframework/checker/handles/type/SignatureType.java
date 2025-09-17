package org.checkerframework.checker.handles.type;

import java.util.List;

public record SignatureType(List<ClassType> parameterTypes, ClassType returnType) implements Type {
}
