import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;
import java.io.IOException;

class GuardWithTestTest {
    void testGuardWithTestSimple(
        @Signature("()void") MethodHandle mh00,
        @Signature("()boolean") MethodHandle mh01,
        @Signature("()int") MethodHandle mh02,
        @Signature("(float,int)int") MethodHandle mh03,
        @Signature("(float)boolean") MethodHandle mh04,
        @Signature("(float,int,double)boolean") MethodHandle mh05,
        MethodHandle mhUnknown
    ) throws Throwable {
        @Signature("()void") MethodHandle mh10 = MethodHandles.guardWithTest(mh01, mh00, mh00);
        @Signature("()int") MethodHandle mh11 = MethodHandles.guardWithTest(mh01, mh02, mh02);
        @Signature("(float,int)int") MethodHandle mh12 = MethodHandles.guardWithTest(mh01, mh03, mh03);
        @Signature("(float,int)int") MethodHandle mh13 = MethodHandles.guardWithTest(mh04, mh03, mh03);

        // :: error: (methodhandles.guardwithtest.test.return.type)
        MethodHandle mh20 = MethodHandles.guardWithTest(mh00, mh00, mh00);
        // :: error: (methodhandles.guardwithtest.return.mismatch)
        MethodHandle mh21 = MethodHandles.guardWithTest(mh01, mh01, mh00);
        // :: error: (methodhandles.guardwithtest.parameters.mismatch)
        MethodHandle mh22 = MethodHandles.guardWithTest(mh01, mh02, mh03);
        // :: error: (methodhandles.guardwithtest.parameters.test.mismtach)
        MethodHandle mh23 = MethodHandles.guardWithTest(mh05, mh03, mh03);

        // :: error: (unknown.input)
        MethodHandles.guardWithTest(mhUnknown, mh00, mh00);
        // :: error: (unknown.input)
        MethodHandles.guardWithTest(mh01, mhUnknown, mh00);
        // :: error: (unknown.input)
        MethodHandles.guardWithTest(mh01, mh00, mhUnknown);
    }
}
