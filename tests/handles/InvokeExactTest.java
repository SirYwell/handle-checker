import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;

class InvokeExactTest {
    void testInvokeExact(
        @Signature("(Object)void") MethodHandle mh00,
        @Signature("(int)int") MethodHandle mh01,
        @Signature("()double") MethodHandle mh02
    ) throws Throwable {
        // mh00.invokeExact(new Object());
        // int i00 = (int) mh01.invokeExact(123);
        // double d00 = (double) mh02.invokeExact();
    }
}
