import java.lang.invoke.MethodHandle;

import org.checkerframework.checker.handles.qual.Signature;

class InvokeTest {
    void testInvoke(
        @Signature("(Object)void") MethodHandle mh00,
        @Signature("(int,double)int") MethodHandle mh01,
        @Signature("()double") MethodHandle mh02
    ) throws Throwable {
        mh00.invoke(new Object());
        int i00 = (int) mh01.invoke(123, 321d);
        double d00 = (double) mh02.invoke();
        // :: error: (methodhandle.astype)
        int i01 = (int) mh02.invoke(123, 321);
        mh00.invoke(null);
        // :: error: (methodhandle.astype)
        mh01.invoke("hello", 321d);
    }
}
