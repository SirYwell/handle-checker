import org.checkerframework.checker.handles.qual.Accessor;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

class ArrayElementVarHandleTest {
    void testArrayElementGetterSimple(
        Class<?> cUnknown
    ) {
        @Accessor("(int[],int;int)") VarHandle vh00 = MethodHandles.arrayElementVarHandle(int[].class);
        @Accessor("(String[][],int;String[])") VarHandle vh01 = MethodHandles.arrayElementVarHandle(String[][].class);

        // :: error: (methodhandles.expected.arraytype)
        VarHandle mh11 = MethodHandles.arrayElementVarHandle(String.class);
        // :: error: (methodhandles.expected.arraytype)
        VarHandle mh12 = MethodHandles.arrayElementVarHandle(int.class);

        // :: error: (methodhandles.expected.arraytype)
        MethodHandles.arrayElementVarHandle(cUnknown);
    }
}