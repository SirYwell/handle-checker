import org.checkerframework.checker.handles.qual.Layout;

import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;

class WithByteAlignmentTest {

    void test(
        MemoryLayout mlUnknown,
        long lUnknown
    ) {
        @Layout("i%1") MemoryLayout ml00 = ValueLayout.JAVA_INT.withByteAlignment(1);
        @Layout("i%2") MemoryLayout ml01 = ValueLayout.JAVA_INT.withByteAlignment(2);
        @Layout("i%16") MemoryLayout ml02 = ValueLayout.JAVA_INT.withByteAlignment(16);

        // :: error: (layout.alignment.not.power.of.2)
        MemoryLayout ml10 = ValueLayout.JAVA_INT.withByteAlignment(0);
        // :: error: (layout.alignment.negative)
        MemoryLayout ml11 = ValueLayout.JAVA_INT.withByteAlignment(-1);
        // :: error: (layout.alignment.not.power.of.2)
        MemoryLayout ml12 = ValueLayout.JAVA_INT.withByteAlignment(3);

        // :: error: (layout.alignment.incompatible)
        mlUnknown.withByteAlignment(8);
        // :: error: (layout.alignment.incompatible)
        ValueLayout.JAVA_BYTE.withByteAlignment(lUnknown);
        // TODO non ValueLayout cases
    }
}
