import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;

class ArrayElementSetterTest {
    void testArrayElementSetterSimple(
        Class<?> cUnknown
    ) {
        @Signature("(int[],int,int)void") MethodHandle mh00 = MethodHandles.arrayElementSetter(int[].class);
        @Signature("(String[][],int,String[])void") MethodHandle mh01 = MethodHandles.arrayElementSetter(String[][].class);

        // :: error: (methodhandles.arraytype)
        MethodHandle mh11 = MethodHandles.arrayElementSetter(String.class);
        // :: error: (methodhandles.arraytype)
        MethodHandle mh12 = MethodHandles.arrayElementSetter(int.class);

        // :: error: (unknown.input)
        MethodHandles.arrayElementSetter(cUnknown);
    }
}