package combined;

import org.checkerframework.checker.handles.qual.Accessor;
import org.checkerframework.checker.handles.qual.Layout;

import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.VarHandle;

class ArrayElementVarHandleTest {

    void test(
        MemorySegment ms, // we want the import
        @Layout("i") MemoryLayout ml00,
        @Layout("i") ValueLayout vl00,
        @Layout("{i}") MemoryLayout ml01,
        @Layout("[2;|{[3;i]}]") MemoryLayout ml02,
        MemoryLayout mlUnknown,
        MemoryLayout.PathElement peUnknown
    ) {
        @Accessor("(MemorySegment,long,long;int)") VarHandle vh00 = ml00.arrayElementVarHandle();
        @Accessor("(MemorySegment,long,long;int)") VarHandle vh01 = vl00.arrayElementVarHandle();
        @Accessor("(MemorySegment,long,long;int)") VarHandle vh02 = ml01.arrayElementVarHandle(MemoryLayout.PathElement.groupElement(0));
        @Accessor("(MemorySegment,long,long,long,long;int)") VarHandle vh03 = ml02.arrayElementVarHandle(
            MemoryLayout.PathElement.sequenceElement(),
            MemoryLayout.PathElement.groupElement(0),
            MemoryLayout.PathElement.sequenceElement(0, 1)
        );

        // :: error: (layout.varhandle.selected.bigtype)
        mlUnknown.arrayElementVarHandle();
        // :: error: (layout.varhandle.selected.bigtype)
        ml01.arrayElementVarHandle(peUnknown);
    }
}
