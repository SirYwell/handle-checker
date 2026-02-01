import org.checkerframework.checker.handles.qual.Layout;

import java.lang.foreign.MemoryLayout;
import java.lang.foreign.SequenceLayout;
import java.lang.foreign.ValueLayout;

class WithElementCountTest {

    void test(
        @Layout("[0;b]") SequenceLayout sl00,
        @Layout("[10;i](name)") SequenceLayout sl01,
        SequenceLayout slUnknown,
        long lUnknown
    ) {
        @Layout("[11;b]") SequenceLayout sl10 = sl00.withElementCount(11);
        @Layout("[2;i](name)") SequenceLayout sl11 = sl01.withElementCount(2);

        // :: error: (layout.sequence.elementcount.negative)
        SequenceLayout sl50 = sl00.withElementCount(-1);

        slUnknown.withElementCount(10);
        // :: error: (unknown.input)
        sl00.withElementCount(lUnknown);
    }
}
