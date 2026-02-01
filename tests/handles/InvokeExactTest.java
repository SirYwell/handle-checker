import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;
import java.util.concurrent.Flow.Subscriber;

class InvokeExactTest {
    void testInvokeExact(
        @Signature("(Object)void") MethodHandle mh00,
        @Signature("(int,double)int") MethodHandle mh01,
        @Signature("()double") MethodHandle mh02,
        @Signature("(Void)void") MethodHandle mh03,
        @Signature("(Subscriber)void") MethodHandle mh04,
        Subscriber<?> subscriber,
        MethodHandle mhUnknown
    ) throws Throwable {
        mh00.invokeExact(new Object());
        int i00 = (int) mh01.invokeExact(123, 321d);
        double d00 = (double) mh02.invokeExact();
        // :: error: (methodhandles.invokeexact.parameter.count)
        int i01 = (int) mh02.invokeExact(123, 321);
        // :: error: (methodhandles.invokeexact.parameter.type)
        mh00.invokeExact(null);
        mh03.invokeExact(null);

        mh04.invokeExact(subscriber);

        // :: error: (methodhandles.invokeexact.unknown.target)
        mhUnknown.invokeExact();
    }
}
