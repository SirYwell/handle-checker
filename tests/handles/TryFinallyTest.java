import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;
import java.io.IOException;

class TryFinallyTest {
    void testTryFinallySimple(
        @Signature("()void") MethodHandle mh00,
        @Signature("(Throwable)void") MethodHandle mh01,
        @Signature("()int") MethodHandle mh02,
        @Signature("(Throwable,int)int") MethodHandle mh03,
        @Signature("(Throwable)int") MethodHandle mh03x,
        @Signature("(double,float)int") MethodHandle mh04,
        @Signature("(Throwable,int,double,float)int") MethodHandle mh05,
        MethodHandle mhUnknown
    ) throws Throwable {
        @Signature("()void") MethodHandle mh10 = MethodHandles.tryFinally(mh00, mh01);
        @Signature("()int") MethodHandle mh11 = MethodHandles.tryFinally(mh02, mh03);
        @Signature("(double,float)int") MethodHandle mh12 = MethodHandles.tryFinally(mh04, mh05);
        @Signature("(double,float)int") MethodHandle mh13 = MethodHandles.tryFinally(mh04, mh03);

        // :: error: (methodhandles.tryfinally.leading.throwable.parameter)
        MethodHandle mh20 = MethodHandles.tryFinally(mh00, mh00);
        // :: error: (methodhandles.tryfinally.leading.result.parameter)
        MethodHandle mh21 = MethodHandles.tryFinally(mh02, mh03x);
        // :: error: (methodhandles.tryfinally.parameters.mismatch)
        MethodHandle mh22 = MethodHandles.tryFinally(mh02, mh05);
        // :: error: (methodhandles.tryfinally.leading.throwable.parameter)
        MethodHandle mh23 = MethodHandles.tryFinally(mh02, mh02);
        // :: error: (methodhandles.guardwithtest.return.mismatch)
        MethodHandle mh24 = MethodHandles.tryFinally(mh00, mh03);

        // :: error: (unknown.input)
        MethodHandles.tryFinally(mhUnknown, mh01);
        // :: error: (unknown.input)
        MethodHandles.tryFinally(mh00, mhUnknown);
    }
}
