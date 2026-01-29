import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;

class ArrayLengthTest {
    void testArrayLengthSimple(
        Class<?> cUnknown
    ) {
        @Signature("(int[])int") MethodHandle mh00 = MethodHandles.arrayLength(int[].class);
        @Signature("(String[][])int") MethodHandle mh01 = MethodHandles.arrayLength(String[][].class);

        // :: error: (methodhandles.arraytype)
        MethodHandle mh11 = MethodHandles.arrayLength(String.class);
        // :: error: (methodhandles.arraytype)
        MethodHandle mh12 = MethodHandles.arrayLength(int.class);

        // :: error: (unknown.input)
        MethodHandles.arrayLength(cUnknown);
    }
}