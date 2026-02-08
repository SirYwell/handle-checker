import org.checkerframework.checker.handles.qual.Layout;

import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;

class SequenceLayoutTest {

    void test(
        @Layout("i(a)") ValueLayout ml00,
        @Layout({"i(a)", "i(b)"}) MemoryLayout ml01,
        @Layout({"{i,c,c}"}) MemoryLayout ml02,
        @Layout({"{i%1,b}%1"}) MemoryLayout ml03,
        MemoryLayout mlUnknown,
        long lUnknown
    ) {
        @Layout("[10;i(a)]") MemoryLayout ml10 = MemoryLayout.sequenceLayout(10, ml00);
        @Layout({"[11;i(a)]", "[11;i(b)]"}) MemoryLayout ml11 = MemoryLayout.sequenceLayout(11, ml01);
        @Layout("[0;[0;[0;b]]]") MemoryLayout ml13 = MemoryLayout.sequenceLayout(0, MemoryLayout.sequenceLayout(0, MemoryLayout.sequenceLayout(0, ValueLayout.JAVA_BYTE)));
        @Layout("[2;{i,c,c}]") MemoryLayout ml14 = MemoryLayout.sequenceLayout(2, ml02);
        @Layout("[2;{i%1,b}%1]") MemoryLayout ml15 = MemoryLayout.sequenceLayout(2, ml03);

        // :: error: (layout.sequence.alignment.mismatch)
        MemoryLayout.sequenceLayout(1, MemoryLayout.structLayout(ValueLayout.JAVA_INT, ValueLayout.JAVA_BYTE));
        // :: error: (layout.sequence.negative.count)
        MemoryLayout.sequenceLayout(-1, ValueLayout.JAVA_INT);

        // :: error: (layout.sequence.unknown)
        MemoryLayout.sequenceLayout(1, mlUnknown);
        // :: error: (layout.sequence.unknown)
        MemoryLayout.sequenceLayout(lUnknown, ValueLayout.JAVA_BYTE);
    }
}
