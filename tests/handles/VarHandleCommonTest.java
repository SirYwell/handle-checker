import java.lang.invoke.VarHandle;

import org.checkerframework.checker.handles.qual.Accessor;

class VarHandleCommonTest {

    void testSimple(
       @Accessor("(int[];int)") VarHandle vh00,
       @Accessor("(int[],double,int;int)") VarHandle vh01,
       VarHandle vhUnknown
    ) {
        boolean b = vhUnknown.hasInvokeExactBehavior();
    }

    void testDataflowHasInvokeExactBehavior(
        @Accessor({"~(int[];int)", "(int[];int)"}) VarHandle vh00,
        @Accessor("(int[];int)") VarHandle vh01
    ) {
        // :: error: (assignment.type.incompatible)
        @Accessor("~(int[];int)") VarHandle vh20 = vh00;
        @Accessor("(int[];int)") VarHandle vh21 = vh00;

        if (vh00.hasInvokeExactBehavior()) {
            // :: error: (assignment.type.incompatible)
            @Accessor("~(int[];int)") VarHandle vh10 = vh00;

            @Accessor("(int[];int)") VarHandle vh11 = vh00;
        } else {
            @Accessor("(int[];int)") VarHandle vh10 = vh00;
            @Accessor("~(int[];int)") VarHandle vh11 = vh00;
        }
        if (vh01.hasInvokeExactBehavior()) {
            // :: error: (assignment.type.incompatible)
            @Accessor("~(int[];int)") VarHandle vh11 = vh01;
        } else {
            @Accessor("(int[];int)") VarHandle vh11 = vh01;
        }
    }
}
