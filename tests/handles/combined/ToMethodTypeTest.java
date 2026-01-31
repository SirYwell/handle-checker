package combined;

import org.checkerframework.checker.handles.qual.Descriptor;
import org.checkerframework.checker.handles.qual.Signature;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemorySegment;
import java.lang.invoke.MethodType;

class ToMethodTypeTest {
    void test(
        @Descriptor("(i,i)i") FunctionDescriptor fd00,
        @Descriptor("([2;i])i") FunctionDescriptor fd01,
        @Descriptor("(){{i}}") FunctionDescriptor fd02,
        @Descriptor("(i,c,b,l,z)") FunctionDescriptor fd03,
        FunctionDescriptor fdUnknown
    ) {
        MemorySegment ignore; // keep import alive
        @Signature("(int,int)int") MethodType mt00 = fd00.toMethodType();
        @Signature("(MemorySegment)int") MethodType mt01 = fd01.toMethodType();
        @Signature("()MemorySegment") MethodType mt02 = fd02.toMethodType();
        @Signature("(int,char,byte,long,boolean)void") MethodType mt03 = fd03.toMethodType();

        fdUnknown.toMethodType();
    }
}
