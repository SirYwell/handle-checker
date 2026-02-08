import org.checkerframework.checker.handles.qual.Descriptor;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;

class ChangeReturnLayoutTest {

    void test(
        @Descriptor("()i") FunctionDescriptor fd00,
        @Descriptor("(i,d,f)") FunctionDescriptor fd01,
        FunctionDescriptor fdUnknown,
        MemoryLayout mlUnknown
    ) {
        @Descriptor("()s") FunctionDescriptor fd10 = fd00.changeReturnLayout(ValueLayout.JAVA_SHORT);
        @Descriptor("(i,d,f)s") FunctionDescriptor fd11 = fd01.changeReturnLayout(ValueLayout.JAVA_SHORT);
        @Descriptor("(i,d,f)i") FunctionDescriptor fd12 = fd11.changeReturnLayout(ValueLayout.JAVA_INT);

        // :: error: (functiondescriptor.return.padding)
        fd00.changeReturnLayout(MemoryLayout.paddingLayout(1));

        fdUnknown.changeReturnLayout(ValueLayout.JAVA_INT);
        // :: error: (functiondescriptor.return.padding)
        fd00.changeReturnLayout(mlUnknown);
    }
}
