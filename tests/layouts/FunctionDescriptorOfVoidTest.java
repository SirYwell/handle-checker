import org.checkerframework.checker.handles.qual.Descriptor;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;

class FunctionDescriptorOfVoidTest {

    void test(
        MemoryLayout mlUnknown
    ) {
        @Descriptor("(i,i)") FunctionDescriptor fd00 = FunctionDescriptor.ofVoid(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT);
        @Descriptor("(|{},i,b,{})") FunctionDescriptor fd01 = FunctionDescriptor.ofVoid(
            MemoryLayout.unionLayout(),
            ValueLayout.JAVA_INT, ValueLayout.JAVA_BYTE, MemoryLayout.structLayout()
        );
        // :: error: (assignment.type.incompatible)
        @Descriptor("(|{},i,b,{})i") FunctionDescriptor fd02 = FunctionDescriptor.ofVoid(
            MemoryLayout.unionLayout(),
            ValueLayout.JAVA_INT, ValueLayout.JAVA_BYTE, MemoryLayout.structLayout()
        );

        // :: error: (functiondescriptor.return.padding)
        FunctionDescriptor.of(mlUnknown);
    }
}
