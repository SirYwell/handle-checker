import org.checkerframework.checker.handles.qual.Layout;

import java.lang.foreign.MemoryLayout;
import java.lang.foreign.SequenceLayout;

class FlattenTest {

    void test(
        @Layout("[0;[0;b]]") SequenceLayout sl00,
        @Layout({"[10;[5;i]]", "[5;[10;i]]"}) SequenceLayout sl01,
        @Layout({"[10;[5;i]]", "[5;[10;i]]", "[50;i](name)"}) SequenceLayout sl02,
        @Layout("[1;[2;[3;s]]]") SequenceLayout sl03,
        SequenceLayout slUnknown
    ) {
        @Layout("[0;b]") MemoryLayout ml10 = sl00.flatten();
        @Layout("[50;i]") MemoryLayout ml11 = sl01.flatten();
        @Layout("[50;i]") MemoryLayout ml12 = sl02.flatten();
        @Layout("[6;s]") MemoryLayout ml13 = sl03.flatten();

        slUnknown.flatten();
    }
}
