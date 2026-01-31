import org.checkerframework.checker.handles.qual.Descriptor;

import java.lang.foreign.FunctionDescriptor;

class DropReturnLayoutTest {

    void test(
        @Descriptor("()i") FunctionDescriptor fd00,
        @Descriptor("(i,d,f)") FunctionDescriptor fd01,
        FunctionDescriptor fdUnknown
    ) {
        @Descriptor("()") FunctionDescriptor fd10 = fd00.dropReturnLayout();
        @Descriptor("(i,d,f)") FunctionDescriptor fd11 = fd01.dropReturnLayout();
        @Descriptor("(i,d,f)") FunctionDescriptor fd12 = fd11.dropReturnLayout();

        fdUnknown.dropReturnLayout();
    }
}
