package interpretable;

import org.checkerframework.checker.handles.qual.Interpretable;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.VarHandle;

public class Cycles {

    static final MethodHandle a = a();
    static final VarHandle b = b();
    static final VarHandle c = c();

    @Interpretable
    static MethodHandle a() {
        // :: warning: (interpretable.cycle)
        return a();
    }

    @Interpretable
    static VarHandle b() {
        // :: warning: (interpretable.cycle)
        return c();
    }

    @Interpretable
    static VarHandle c() {
        // :: warning: (interpretable.cycle)
        return b();
    }
}
