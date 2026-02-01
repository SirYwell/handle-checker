import java.lang.invoke.VarHandle;

import org.checkerframework.checker.handles.qual.Accessor;

class WithInvokeBehaviorTest {

    void testSimple(
       @Accessor("~(int[];int)") VarHandle vh00,
       @Accessor("(Object;int)") VarHandle vh01,
       VarHandle vhUnknown
    ) {
        @Accessor("~(int[];int)") VarHandle vh10 = vh00.withInvokeBehavior();
        @Accessor("~(Object;int)") VarHandle vh11 = vh01.withInvokeBehavior();

        vhUnknown.withInvokeBehavior();
    }
}
