import java.lang.invoke.VarHandle;

import org.checkerframework.checker.handles.qual.Accessor;

class AccessorSubtypingTest {
    void testSimple(
        @Accessor("(;int)")VarHandle vh00,
        @Accessor(value = "(;int)", exact = false) VarHandle vh01
        ) {
        @Accessor(value = "(;int)", exact = true) VarHandle vh10 = vh00;
        @Accessor(value = "(;int)", exact = false) VarHandle vh11 = vh00;

        // :: error: (assignment.type.incompatible)
        @Accessor(value = "(;int)", exact = true) VarHandle vh20 = vh01;
        @Accessor(value = "(;int)", exact = false) VarHandle vh21 = vh01;
    }
}
