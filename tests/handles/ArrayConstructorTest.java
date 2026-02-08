import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

class ArrayConstructorTest {
    void testArrayConstructorSimple(
        Class<?> cUnknown
    ) {
        @Signature("(int)int[]") MethodHandle mh00 = MethodHandles.arrayConstructor(int[].class);
        @Signature("(int)String[][]") MethodHandle mh01 = MethodHandles.arrayConstructor(String[][].class);


        // :: error: (methodhandles.expected.arraytype)
        MethodHandle mh11 = MethodHandles.arrayConstructor(String.class);
        // :: error: (methodhandles.expected.arraytype)
        MethodHandle mh12 = MethodHandles.arrayConstructor(int.class);

        // :: error: (methodhandles.expected.arraytype)
        MethodHandles.arrayConstructor(cUnknown);
    }
}