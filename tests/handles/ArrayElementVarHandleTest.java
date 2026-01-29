import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

import org.checkerframework.checker.handles.qual.Accessor;

class ArrayElementVarHandleTest {
    void testArrayElementGetterSimple(
        Class<?> cUnknown
    ) {
        @Accessor("(int[],int;int)") VarHandle vh00 = MethodHandles.arrayElementVarHandle(int[].class);
        @Accessor("(String[][],int;String[])") VarHandle vh01 = MethodHandles.arrayElementVarHandle(String[][].class);

        // :: error: (methodhandles.arraytype)
        VarHandle mh11 = MethodHandles.arrayElementVarHandle(String.class);
        // :: error: (methodhandles.arraytype)
        VarHandle mh12 = MethodHandles.arrayElementVarHandle(int.class);

        // :: error: (unknown.input)
        MethodHandles.arrayElementVarHandle(cUnknown);
    }
}