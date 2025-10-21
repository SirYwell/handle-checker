package org.checkerframework.checker.handles;

import javax.lang.model.type.TypeMirror;

import org.checkerframework.framework.flow.CFAbstractAnalysis;
import org.checkerframework.framework.flow.CFAbstractValue;
import org.checkerframework.javacutil.AnnotationMirrorSet;

public class HandleValue extends CFAbstractValue<HandleValue> {
    protected HandleValue(final CFAbstractAnalysis<HandleValue, ?, ?> analysis,
                          final AnnotationMirrorSet annotations,
                          final TypeMirror underlyingType) {
        super(analysis, annotations, underlyingType);
    }
}
