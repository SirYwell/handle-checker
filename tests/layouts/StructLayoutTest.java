import org.checkerframework.checker.handles.qual.Layout;

import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;

class StructLayoutTest {

    void test(
        @Layout("i(a)") ValueLayout ml00,
        @Layout({"i(a)", "i(b)"}) MemoryLayout ml01,
        MemoryLayout mlUnknown
    ) {
        @Layout("{i(a)}") MemoryLayout ml10 = MemoryLayout.structLayout(ml00);
        @Layout("{i(a),i(a)}") MemoryLayout ml11 = MemoryLayout.structLayout(ml00, ml00);
        @Layout({"{i(a),i(a)}", "{i(a),i(b)}", "{i(b),i(a)}", "{i(b),i(b)}"}) MemoryLayout ml12 = MemoryLayout.structLayout(ml01, ml01);
        @Layout("{{{}}}") MemoryLayout ml13 = MemoryLayout.structLayout(MemoryLayout.structLayout(MemoryLayout.structLayout()));
        @Layout("{{{i(a)}}}") MemoryLayout ml14 = MemoryLayout.structLayout(MemoryLayout.structLayout(MemoryLayout.structLayout(ml00)));

        @Layout("{i,i}") MemoryLayout ml20 = MemoryLayout.structLayout(
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT
        );
        @Layout("{i,b}") MemoryLayout ml21 = MemoryLayout.structLayout(
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_BYTE
        );
        @Layout("{i,c,b}") MemoryLayout ml22 = MemoryLayout.structLayout(
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_CHAR,
            ValueLayout.JAVA_BYTE
        );

        // :: error: (layout.alignment.mismatch)
        MemoryLayout.structLayout(
            ValueLayout.JAVA_BYTE,
            ValueLayout.JAVA_INT
        );

        @Layout("{b,i%1}") MemoryLayout ml23 = MemoryLayout.structLayout(
            ValueLayout.JAVA_BYTE,
            ValueLayout.JAVA_INT_UNALIGNED
        );

        // :: error: (layout.alignment.mismatch)
        MemoryLayout.structLayout(mlUnknown, mlUnknown);
    }
}
