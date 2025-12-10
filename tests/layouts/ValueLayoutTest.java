import org.checkerframework.checker.handles.qual.Layout;

import java.lang.foreign.ValueLayout;

class ValueLayoutTest {
    void test() {
        @Layout("a") ValueLayout ADD = ValueLayout.ADDRESS;
        @Layout("a%1") ValueLayout ADD_U = ValueLayout.ADDRESS_UNALIGNED;
        @Layout("z") ValueLayout BOO = ValueLayout.JAVA_BOOLEAN;
        @Layout("b") ValueLayout BYT = ValueLayout.JAVA_BYTE;
        @Layout("s") ValueLayout SHO = ValueLayout.JAVA_SHORT;
        @Layout("s%1") ValueLayout SHO_U = ValueLayout.JAVA_SHORT_UNALIGNED;
        @Layout("c") ValueLayout CHA = ValueLayout.JAVA_CHAR;
        @Layout("c%1") ValueLayout CHA_U = ValueLayout.JAVA_CHAR_UNALIGNED;
        @Layout("i") ValueLayout INT = ValueLayout.JAVA_INT;
        @Layout("i%1") ValueLayout INT_U = ValueLayout.JAVA_INT_UNALIGNED;
        @Layout("l") ValueLayout LON = ValueLayout.JAVA_LONG;
        @Layout("l%1") ValueLayout LON_U = ValueLayout.JAVA_LONG_UNALIGNED;
        @Layout("f") ValueLayout FLO = ValueLayout.JAVA_FLOAT;
        @Layout("f%1") ValueLayout FLO_U = ValueLayout.JAVA_FLOAT_UNALIGNED;
        @Layout("d") ValueLayout DOU = ValueLayout.JAVA_DOUBLE;
        @Layout("d%1") ValueLayout DOU_U = ValueLayout.JAVA_DOUBLE_UNALIGNED;
    }
}