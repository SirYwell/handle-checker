package org.checkerframework.checker.handles;

import java.util.List;
import javax.lang.model.type.TypeMirror;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.common.basetype.BaseTypeChecker;
import org.checkerframework.dataflow.analysis.TransferResult;
import org.checkerframework.dataflow.cfg.ControlFlowGraph;
import org.checkerframework.dataflow.cfg.node.LocalVariableNode;
import org.checkerframework.dataflow.cfg.node.ReturnNode;
import org.checkerframework.framework.flow.CFAbstractAnalysis;
import org.checkerframework.framework.flow.CFAbstractValue;
import org.checkerframework.javacutil.AnnotationMirrorSet;

public class HandleAnalysis extends CFAbstractAnalysis<HandleValue, HandleStore, HandleTransfer> {
    public HandleAnalysis(final BaseTypeChecker checker,
                          final HandleAnnotatedTypeFactory factory,
                          final int maxCountBeforeWidening) {
        super(checker, factory, maxCountBeforeWidening);
    }

    public HandleAnalysis(final BaseTypeChecker checker,
                          final HandleAnnotatedTypeFactory factory) {
        super(checker, factory);
    }

    @Override
    public HandleStore createEmptyStore(final boolean sequentialSemantics) {
        return new HandleStore(this, sequentialSemantics);
    }

    @Override
    public HandleStore createCopiedStore(final HandleStore handleStore) {
        return new HandleStore(handleStore);
    }

    @Override
    public @Nullable HandleValue createAbstractValue(final AnnotationMirrorSet annotations,
                                                     final TypeMirror underlyingType) {
        return !CFAbstractValue.validateSet(annotations, underlyingType, this.atypeFactory)
            ? null
            : new HandleValue(this, annotations, underlyingType);
    }

    public void onReturn(final ReturnNode n, final TransferResult<HandleValue, HandleStore> p) {

    }

    public void updateInitialStore(HandleStore store, List<LocalVariableNode> parameters) {

    }

    public ControlFlowGraph cfg() {
        return this.cfg;
    }
}
