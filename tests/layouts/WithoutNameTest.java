import org.checkerframework.checker.handles.qual.Layout;

import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;

class WithoutNameTest {

    void test(
        @Layout("i(a)") ValueLayout ml00,
        @Layout({"i(a)", "i(b)"}) MemoryLayout ml01,
        MemoryLayout mlUnknown,
        String sUnknown
    ) {
        @Layout("i") MemoryLayout ml10 = ml00.withoutName();
        @Layout("i") MemoryLayout ml11 = ml01.withoutName();

        // :: error: (assignment.type.incompatible)
        @Layout("b") MemoryLayout ml20 = ValueLayout.JAVA_BYTE.withName(sUnknown).withoutName();

        mlUnknown.withoutName();
    }
}
