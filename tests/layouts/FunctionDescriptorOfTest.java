import org.checkerframework.checker.handles.qual.Descriptor;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;

class FunctionDescriptorOfTest {

    void test(
        MemoryLayout mlUnknown
    ) {
        @Descriptor("(i)i") FunctionDescriptor fd00 = FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT);
        @Descriptor("(i,b,{})|{}") FunctionDescriptor fd01 = FunctionDescriptor.of(
            MemoryLayout.unionLayout(),
            ValueLayout.JAVA_INT, ValueLayout.JAVA_BYTE, MemoryLayout.structLayout()
        );
        // :: error: (assignment.type.incompatible)
        @Descriptor("(i,c,{})|{}") FunctionDescriptor fd02 = FunctionDescriptor.of(
            MemoryLayout.unionLayout(),
            ValueLayout.JAVA_INT, ValueLayout.JAVA_BYTE, MemoryLayout.structLayout()
        );

        // :: error: (functiondescriptor.argument.padding)
        FunctionDescriptor.of(ValueLayout.JAVA_INT, MemoryLayout.paddingLayout(1));
        // :: error: (functiondescriptor.return.padding)
        FunctionDescriptor.of(MemoryLayout.paddingLayout(1));

        // :: error: (functiondescriptor.return.padding)
        FunctionDescriptor.of(mlUnknown);
        // :: error: (functiondescriptor.return.padding)
        FunctionDescriptor.of(ValueLayout.JAVA_INT, mlUnknown);
    }
}
