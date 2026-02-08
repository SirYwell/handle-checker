import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

class ArrayElementSetterTest {
    void testArrayElementSetterSimple(
        Class<?> cUnknown
    ) {
        @Signature("(int[],int,int)void") MethodHandle mh00 = MethodHandles.arrayElementSetter(int[].class);
        @Signature("(String[][],int,String[])void") MethodHandle mh01 = MethodHandles.arrayElementSetter(String[][].class);

        // :: error: (methodhandles.expected.arraytype)
        MethodHandle mh11 = MethodHandles.arrayElementSetter(String.class);
        // :: error: (methodhandles.expected.arraytype)
        MethodHandle mh12 = MethodHandles.arrayElementSetter(int.class);

        // :: error: (methodhandles.expected.arraytype)
        MethodHandles.arrayElementSetter(cUnknown);
    }
}