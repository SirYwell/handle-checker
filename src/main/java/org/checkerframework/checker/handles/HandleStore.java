package org.checkerframework.checker.handles;

import org.checkerframework.framework.flow.CFAbstractAnalysis;
import org.checkerframework.framework.flow.CFAbstractStore;

public class HandleStore extends CFAbstractStore<HandleValue, HandleStore> {
    protected HandleStore(final CFAbstractAnalysis<HandleValue, HandleStore, ?> analysis,
                          final boolean sequentialSemantics) {
        super(analysis, sequentialSemantics);
    }

    public HandleStore(final HandleStore handleStore) {
        super(handleStore);
    }
}
