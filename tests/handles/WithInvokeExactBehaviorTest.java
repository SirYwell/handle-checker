import java.lang.invoke.VarHandle;

import org.checkerframework.checker.handles.qual.Accessor;

class WithInvokeExactBehaviorTest {

    void testSimple(
       @Accessor("~(int[];int)") VarHandle vh00,
       @Accessor("(Object;int)") VarHandle vh01,
       VarHandle vhUnknown
    ) {
        @Accessor("(int[];int)") VarHandle vh10 = vh00.withInvokeExactBehavior();
        @Accessor("(Object;int)") VarHandle vh11 = vh01.withInvokeExactBehavior();

        // :: error: (assignment.type.incompatible)
        @Accessor("~(int[];int)") VarHandle vh20 = vh00.withInvokeExactBehavior();
        // :: error: (assignment.type.incompatible)
        @Accessor("~(Object;int)") VarHandle vh21 = vh01.withInvokeExactBehavior();

        vhUnknown.withInvokeExactBehavior();
    }
}
