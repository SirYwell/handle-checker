import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

class ArrayLengthTest {
    void testArrayLengthSimple(
        Class<?> cUnknown
    ) {
        @Signature("(int[])int") MethodHandle mh00 = MethodHandles.arrayLength(int[].class);
        @Signature("(String[][])int") MethodHandle mh01 = MethodHandles.arrayLength(String[][].class);

        // :: error: (methodhandles.expected.arraytype)
        MethodHandle mh11 = MethodHandles.arrayLength(String.class);
        // :: error: (methodhandles.expected.arraytype)
        MethodHandle mh12 = MethodHandles.arrayLength(int.class);

        // :: error: (methodhandles.expected.arraytype)
        MethodHandles.arrayLength(cUnknown);
    }
}