import java.lang.invoke.VarHandle;

import org.checkerframework.checker.handles.qual.Accessor;

class AccessorSubtypingTest {
    void testSimple(
        @Accessor("(;int)")VarHandle vh00,
        @Accessor("~(;int)") VarHandle vh01
        ) {
        @Accessor("(;int)") VarHandle vh10 = vh00;
        // :: error: (assignment.type.incompatible)
        @Accessor("~(;int)") VarHandle vh11 = vh00;

        @Accessor("(;int)") VarHandle vh20 = vh01;
        @Accessor("~(;int)") VarHandle vh21 = vh01;
    }
}
