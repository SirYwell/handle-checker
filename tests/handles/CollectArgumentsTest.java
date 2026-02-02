import org.checkerframework.checker.handles.qual.*;
import org.checkerframework.checker.handles.type.SignatureType;

import java.lang.invoke.*;
import java.io.IOException;
import java.util.List;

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

        // :: error: (unknown.input)
        MethodHandles.collectArguments(mhUnknown, 0, mh00);
        // :: error: (unknown.input)
        MethodHandles.collectArguments(mh00, iUnknown, mh00);
        // :: error: (unknown.input)
        MethodHandles.collectArguments(mh00, 0, mhUnknown);
    }
}
