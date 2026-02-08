import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

class InvokeTest {
    void testInvoke(
        @Signature("(Object)void") MethodHandle mh00,
        @Signature("(int,double)int") MethodHandle mh01,
        @Signature("()double") MethodHandle mh02,
        @Signature("(int...)void") MethodHandle mh03,
        @Signature("(Object...)void") MethodHandle mh04,
        MethodHandle mh05
    ) throws Throwable {
        mh00.invoke(new Object());
        int i00 = (int) mh01.invoke(123, 321d);
        double d00 = (double) mh02.invoke();
        // :: error: (methodhandle.astype)
        int i01 = (int) mh02.invoke(123, 321);
        mh00.invoke(null);
        // :: error: (methodhandle.astype)
        mh01.invoke("hello", 321d);
        mh03.invoke();
        mh03.invoke(1, 2, 3);
        mh04.invoke();
        mh04.invoke(1, 2, 3);
        mh04.invoke(1, 2, 3, "x", 9d);
        // :: error: (methodhandle.astype)
        mh05.invoke();

        // :: error: (methodhandles.identity.void)
        // :: error: (methodhandle.astype)
        MethodHandles.identity(void.class).invoke();
    }
}
