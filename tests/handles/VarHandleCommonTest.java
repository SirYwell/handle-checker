import java.lang.invoke.VarHandle;

import org.checkerframework.checker.handles.qual.Accessor;

class VarHandleCommonTest {

    void testSimple(
       @Accessor("(int[];int)") VarHandle vh00,
       @Accessor("(int[],double,int;int)") VarHandle vh01
    ) {
    }
}
