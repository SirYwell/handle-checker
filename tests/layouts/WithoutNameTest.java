import org.checkerframework.checker.handles.qual.Layout;

import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;

class WithoutNameTest {

    void test(
        @Layout("i(a)") ValueLayout ml00,
        @Layout({"i(a)", "i(b)"}) MemoryLayout ml01
    ) {
        @Layout("i") MemoryLayout ml10 = ml00.withoutName();
        @Layout("i") MemoryLayout ml11 = ml01.withoutName();
    }
}
