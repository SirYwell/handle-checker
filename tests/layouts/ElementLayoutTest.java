import org.checkerframework.checker.handles.qual.Layout;

import java.lang.foreign.MemoryLayout;
import java.lang.foreign.SequenceLayout;

class ElementLayoutTest {

    void test(
        @Layout("[0;b]") SequenceLayout sl00,
        @Layout("[10;{i(a)}(b)]") SequenceLayout sl01,
        SequenceLayout slUnknown
    ) {
        @Layout("b") MemoryLayout ml10 = sl00.elementLayout();
        @Layout("{i(a)}(b)") MemoryLayout ml11 = sl01.elementLayout();

        slUnknown.elementLayout();
    }
}
