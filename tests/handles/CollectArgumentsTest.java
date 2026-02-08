import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

class CollectArgumentsTest {
    void testCollectArgumentsSimple(
        @Signature("()void") MethodHandle mh00,
        @Signature("(int)void") MethodHandle mh01,
        @Signature("()long") MethodHandle mh02,
        MethodHandle mhUnknown,
        int iUnknown
    ) throws Throwable {
        @Signature("()void") MethodHandle mh10 = MethodHandles.collectArguments(mh00, 0, mh00);
        @Signature("(int)void") MethodHandle mh11 = MethodHandles.collectArguments(mh00, 0, mh01);
        @Signature("(int)void") MethodHandle mh12 = MethodHandles.collectArguments(mh01, 0, mh00);
        @Signature("(int,int)void") MethodHandle mh13 = MethodHandles.collectArguments(mh01, 0, mh01);
        @Signature("(int,int)void") MethodHandle mh14 = MethodHandles.collectArguments(mh01, 1, mh01);

        // :: error: (methodhandles.collectarguments.pos)
        MethodHandle mh20 = MethodHandles.collectArguments(mh00, 1, mh00);
        // :: error: (methodhandles.collectarguments.pos)
        MethodHandle mh21 = MethodHandles.collectArguments(mh00, -1, mh00);
        // :: error: (methodhandles.collectarguments.pos)
        MethodHandle mh23 = MethodHandles.collectArguments(mh01, 2, mh00);
        // :: error: (methodhandles.collectarguments.type.mismatch)
        MethodHandle mh24 = MethodHandles.collectArguments(mh01, 0, mh02);

        // :: error: (methodhandles.collectarguments.type.mismatch)
        MethodHandles.collectArguments(mhUnknown, 0, mh00);
        // :: error: (methodhandles.collectarguments.type.mismatch)
        MethodHandles.collectArguments(mh00, iUnknown, mh00);
        // :: error: (methodhandles.collectarguments.type.mismatch)
        MethodHandles.collectArguments(mh00, 0, mhUnknown);
    }
}
