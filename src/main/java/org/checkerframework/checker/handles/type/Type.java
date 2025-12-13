package org.checkerframework.checker.handles.type;

import javax.lang.model.util.Types;

public sealed interface Type permits AccessorType, BooleanType, ClassType, DescriptorType, IntType, LayoutType, LongType, PathElementType, SignatureType, StringType {

    boolean isSameType(Type other, Types types);

    boolean isSubtype(Type supertype, Types types);
}
