import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;

class ArrayElementGetterTest {
    void testArrayElementGetterSimple(
        Class<?> cUnknown
    ) {
        @Signature("(int[],int)int") MethodHandle mh00 = MethodHandles.arrayElementGetter(int[].class);
        @Signature("(String[][],int)String[]") MethodHandle mh01 = MethodHandles.arrayElementGetter(String[][].class);

        // :: error: (methodhandles.arraytype)
        MethodHandle mh11 = MethodHandles.arrayElementGetter(String.class);
        // :: error: (methodhandles.arraytype)
        MethodHandle mh12 = MethodHandles.arrayElementGetter(int.class);

        // :: error: (unknown.input)
        MethodHandles.arrayElementGetter(cUnknown);
    }
}