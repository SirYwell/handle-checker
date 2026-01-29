import org.checkerframework.checker.handles.qual.Descriptor;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;

class AppendArgumentLayoutsTest {
    void test(
        @Descriptor("()") FunctionDescriptor fd00,
        @Descriptor("()s") FunctionDescriptor fd01,
        @Descriptor("(i,d)") FunctionDescriptor fd02,
        FunctionDescriptor fdUnknown,
        MemoryLayout mlUnknown
    ) {
        @Descriptor("(i)") FunctionDescriptor fd10 = fd00.appendArgumentLayouts(ValueLayout.JAVA_INT);
        @Descriptor("(i,{})") FunctionDescriptor fd11 = fd00.appendArgumentLayouts(ValueLayout.JAVA_INT, MemoryLayout.structLayout());
        @Descriptor("()") FunctionDescriptor fd12 = fd00.appendArgumentLayouts();

        @Descriptor("(i)s") FunctionDescriptor fd20 = fd01.appendArgumentLayouts(ValueLayout.JAVA_INT);
        @Descriptor("(i,{})s") FunctionDescriptor fd21 = fd01.appendArgumentLayouts(ValueLayout.JAVA_INT, MemoryLayout.structLayout());

        @Descriptor("(i,d,i)") FunctionDescriptor fd30 = fd02.appendArgumentLayouts(ValueLayout.JAVA_INT);
        @Descriptor("(i,d,i,{})") FunctionDescriptor fd31 = fd02.appendArgumentLayouts(ValueLayout.JAVA_INT, MemoryLayout.structLayout());

        // :: error: (functiondescriptor.argument.padding)
        fd00.appendArgumentLayouts(MemoryLayout.paddingLayout(1));

        // :: error: (unknown.input)
        fdUnknown.appendArgumentLayouts(ValueLayout.JAVA_INT);
        // :: error: (unknown.input)
        fd00.appendArgumentLayouts(mlUnknown);
    }
}
