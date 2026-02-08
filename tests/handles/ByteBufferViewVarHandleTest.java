import org.checkerframework.checker.handles.qual.Accessor;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

class ByteBufferViewVarHandleTest {
    void testArrayElementGetterSimple(
        Class<?> cUnknown
    ) {
        ByteBuffer bb; // avoid accidental import removal, needed for accessor parsing
        @Accessor("(ByteBuffer,int;int)") VarHandle vh00 =
            MethodHandles.byteBufferViewVarHandle(int[].class, ByteOrder.nativeOrder());
        @Accessor("(ByteBuffer,int;long)") VarHandle vh01 =
            MethodHandles.byteBufferViewVarHandle(long[].class, ByteOrder.nativeOrder());
        @Accessor("(ByteBuffer,int;double)") VarHandle vh02 =
            MethodHandles.byteBufferViewVarHandle(double[].class, ByteOrder.nativeOrder());
        @Accessor("(ByteBuffer,int;char)") VarHandle vh03 =
            MethodHandles.byteBufferViewVarHandle(char[].class, ByteOrder.nativeOrder());

        // :: error: (methodhandles.expected.numeric.arraytype)
        VarHandle mh11 = MethodHandles.byteBufferViewVarHandle(String[].class, ByteOrder.nativeOrder());
        // :: error: (methodhandles.expected.numeric.arraytype)
        VarHandle mh12 = MethodHandles.byteBufferViewVarHandle(int[][].class, ByteOrder.nativeOrder());
        // :: error: (methodhandles.expected.numeric.arraytype)
        VarHandle mh13 = MethodHandles.byteBufferViewVarHandle(byte[].class, ByteOrder.nativeOrder());

        // :: error: (methodhandles.expected.numeric.arraytype)
        MethodHandles.byteBufferViewVarHandle(cUnknown, ByteOrder.nativeOrder());
    }
}