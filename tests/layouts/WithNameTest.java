import org.checkerframework.checker.handles.qual.Layout;

import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;

class WithNameTest {

    void test() {
        @Layout("i(x)") MemoryLayout ml00 = ValueLayout.JAVA_INT.withName("x");
        @Layout("i(xyz)") MemoryLayout ml01 = ValueLayout.JAVA_INT.withName("xyz");
        @Layout("i(abc)") MemoryLayout ml02 = ValueLayout.JAVA_INT.withName("xyz").withName("abc");
    }
}
