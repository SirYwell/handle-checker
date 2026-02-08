import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

class ArrayElementGetterTest {
    void testArrayElementGetterSimple(
        Class<?> cUnknown
    ) {
        @Signature("(int[],int)int") MethodHandle mh00 = MethodHandles.arrayElementGetter(int[].class);
        @Signature("(String[][],int)String[]") MethodHandle mh01 = MethodHandles.arrayElementGetter(String[][].class);

        // :: error: (methodhandles.expected.arraytype)
        MethodHandle mh11 = MethodHandles.arrayElementGetter(String.class);
        // :: error: (methodhandles.expected.arraytype)
        MethodHandle mh12 = MethodHandles.arrayElementGetter(int.class);

        // :: error: (methodhandles.expected.arraytype)
        MethodHandles.arrayElementGetter(cUnknown);
    }
}