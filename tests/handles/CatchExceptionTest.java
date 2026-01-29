import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;
import java.io.IOException;

class CatchExceptionTest {
    void testCatchExceptionSimple(
        @Signature("(Object)void") MethodHandle mh00,
        @Signature("()void") MethodHandle mh01,
        @Signature("(Exception)void") MethodHandle mh02,
        @Signature("(Exception,int)void") MethodHandle mh03,
        @Signature("(int)void") MethodHandle mh04,
        @Signature("(int,double)void") MethodHandle mh05,
        @Signature("(Exception,int,float)void") MethodHandle mh06,
        MethodHandle mhUnknown,
        Class<? extends Throwable> cUnknown
    ) throws Throwable {
        @Signature("()void") MethodHandle mh10 = MethodHandles.catchException(mh01, Throwable.class, mh00);
        @Signature("()void") MethodHandle mh11 = MethodHandles.catchException(mh01, IOException.class, mh00);

        // :: error: (methodhandles.catchexception.leadingexception)
        MethodHandle mh20 = MethodHandles.catchException(mh01, Throwable.class, mh02);
        @Signature("()void") MethodHandle mh21 = MethodHandles.catchException(mh01, IOException.class, mh02);

        @Signature("(int)void") MethodHandle mh30 = MethodHandles.catchException(mh04, Exception.class, mh03);
        @Signature("(int,double)void") MethodHandle mh31 = MethodHandles.catchException(mh05, Exception.class, mh03);
        // :: error: (methodhandles.catchexception.leadingexception)
        MethodHandle mh32 = MethodHandles.catchException(mh05, Throwable.class, mh06);
        // :: error: (methodhandles.catchexception.leadingexception)
        MethodHandle mh33 = MethodHandles.catchException(mh04, Throwable.class, mh06);

        // :: error: (unknown.input)
        MethodHandles.catchException(mhUnknown, Exception.class, mh03);
        // :: error: (unknown.input)
        MethodHandles.catchException(mh04, Exception.class, mhUnknown);
        // :: error: (unknown.input)
        MethodHandles.catchException(mh04, Exception.class, mhUnknown);
    }
}
