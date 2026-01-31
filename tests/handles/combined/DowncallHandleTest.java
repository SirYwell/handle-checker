package combined;

import org.checkerframework.checker.handles.qual.Descriptor;
import org.checkerframework.checker.handles.qual.Signature;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SegmentAllocator;
import java.lang.invoke.MethodHandle;

class DowncallHandleTest {

    void test(
        @Descriptor("(i,i)i") FunctionDescriptor fd00,
        @Descriptor("(i,i){}") FunctionDescriptor fd01,
        MemorySegment ms,
        SegmentAllocator alloc, // keep import around
        FunctionDescriptor fdUnknown
    ) {
        Linker linker = Linker.nativeLinker();
        @Signature("(MemorySegment,int,int)int") MethodHandle mh00 = linker.downcallHandle(fd00);
        @Signature("(int,int)int") MethodHandle mh01 = linker.downcallHandle(ms, fd00);
        @Signature("(MemorySegment,SegmentAllocator,int,int)MemorySegment") MethodHandle mh02 = linker.downcallHandle(fd01);
        @Signature("(SegmentAllocator,int,int)MemorySegment") MethodHandle mh03 = linker.downcallHandle(ms, fd01);

        linker.downcallHandle(fdUnknown);
    }
}
