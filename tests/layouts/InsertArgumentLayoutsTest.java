import org.checkerframework.checker.handles.qual.Descriptor;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;

class InsertArgumentLayoutsTest {
    void test(
        @Descriptor("()") FunctionDescriptor fd00,
        @Descriptor("()s") FunctionDescriptor fd01,
        @Descriptor("(i,d)") FunctionDescriptor fd02,
        FunctionDescriptor fdUnknown,
        MemoryLayout mlUnknown,
        int iUnknown
    ) {
        @Descriptor("(i)") FunctionDescriptor fd10 = fd00.insertArgumentLayouts(0, ValueLayout.JAVA_INT);
        @Descriptor("(i,{})") FunctionDescriptor fd11 = fd00.insertArgumentLayouts(0, ValueLayout.JAVA_INT, MemoryLayout.structLayout());
        @Descriptor("()") FunctionDescriptor fd12 = fd00.insertArgumentLayouts(0);

        @Descriptor("(i)s") FunctionDescriptor fd20 = fd01.insertArgumentLayouts(0, ValueLayout.JAVA_INT);
        @Descriptor("(i,{})s") FunctionDescriptor fd21 = fd01.insertArgumentLayouts(0, ValueLayout.JAVA_INT, MemoryLayout.structLayout());

        @Descriptor("(i,i,d)") FunctionDescriptor fd30 = fd02.insertArgumentLayouts(1, ValueLayout.JAVA_INT);
        @Descriptor("(i,i,{},d)") FunctionDescriptor fd31 = fd02.insertArgumentLayouts(1, ValueLayout.JAVA_INT, MemoryLayout.structLayout());

        // :: error: (functiondescriptor.argument.padding)
        fd00.insertArgumentLayouts(0, MemoryLayout.paddingLayout(1));
        // :: error: (functiondescriptor.argument.index)
        fd00.insertArgumentLayouts(-1, ValueLayout.JAVA_INT);
        // :: error: (functiondescriptor.argument.index)
        fd00.insertArgumentLayouts(1, ValueLayout.JAVA_INT);

        // :: error: (functiondescriptor.argument.index)
        fdUnknown.insertArgumentLayouts(0, ValueLayout.JAVA_INT);
        // :: error: (functiondescriptor.argument.index)
        fd00.insertArgumentLayouts(iUnknown, ValueLayout.JAVA_INT);
        // :: error: (functiondescriptor.argument.padding)
        fd00.insertArgumentLayouts(0, mlUnknown);
    }
}
