import org.checkerframework.checker.handles.qual.Accessor;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.nio.ByteOrder;

class ByteArrayViewVarHandleTest {
    void testArrayElementGetterSimple(
        Class<?> cUnknown
    ) {
        @Accessor("(byte[],int;int)") VarHandle vh00 =
            MethodHandles.byteArrayViewVarHandle(int[].class, ByteOrder.nativeOrder());
        @Accessor("(byte[],int;long)") VarHandle vh01 =
            MethodHandles.byteArrayViewVarHandle(long[].class, ByteOrder.nativeOrder());
        @Accessor("(byte[],int;double)") VarHandle vh02 =
            MethodHandles.byteArrayViewVarHandle(double[].class, ByteOrder.nativeOrder());
        @Accessor("(byte[],int;char)") VarHandle vh03 =
            MethodHandles.byteArrayViewVarHandle(char[].class, ByteOrder.nativeOrder());

        // :: error: (methodhandles.expected.numeric.arraytype)
        VarHandle mh11 = MethodHandles.byteArrayViewVarHandle(String[].class, ByteOrder.nativeOrder());
        // :: error: (methodhandles.expected.numeric.arraytype)
        VarHandle mh12 = MethodHandles.byteArrayViewVarHandle(int[][].class, ByteOrder.nativeOrder());
        // :: error: (methodhandles.expected.numeric.arraytype)
        VarHandle mh13 = MethodHandles.byteArrayViewVarHandle(byte[].class, ByteOrder.nativeOrder());

        // :: error: (methodhandles.expected.numeric.arraytype)
        MethodHandles.byteArrayViewVarHandle(cUnknown, ByteOrder.nativeOrder());
    }
}