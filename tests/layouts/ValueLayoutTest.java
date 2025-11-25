import org.checkerframework.checker.handles.qual.Layout;
import org.checkerframework.checker.handles.type.LayoutType;

import java.lang.foreign.ValueLayout;

class ValueLayoutTest {
    void test() {
        @Layout("z") ValueLayout BOO = ValueLayout.JAVA_BOOLEAN;
        @Layout("b") ValueLayout BYT = ValueLayout.JAVA_BYTE;
        @Layout("s") ValueLayout SHO = ValueLayout.JAVA_SHORT;
    }
}