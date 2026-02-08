import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

class FoldArgumentsTest {
    void testFoldArgumentsSimple(
        @Signature("()void") MethodHandle mh00,
        @Signature("(int)void") MethodHandle mh01,
        @Signature("()int") MethodHandle mh02,
        @Signature("(float,int)int") MethodHandle mh03,
        @Signature("(int)float") MethodHandle mh04,
        @Signature("(float)float") MethodHandle mh05,
        MethodHandle mhUnknown,
        int iUnknown
    ) throws Throwable {
        @Signature("()void") MethodHandle mh10 = MethodHandles.foldArguments(mh00, 0, mh00);
        @Signature("()void") MethodHandle mh11 = MethodHandles.foldArguments(mh00, mh00);
        @Signature("(int)void") MethodHandle mh12 = MethodHandles.foldArguments(mh01, mh00);
        @Signature("()void") MethodHandle mh13 = MethodHandles.foldArguments(mh01, mh02);
        @Signature("(int)int") MethodHandle mh14 = MethodHandles.foldArguments(mh03, mh04);

        // :: error: (methodhandles.foldarguments.pos.negative)
        MethodHandle mh20 = MethodHandles.foldArguments(mh01, -2, mh00);
        // :: error: (methodhandles.foldarguments.pos.outofbounds)
        MethodHandle mh21 = MethodHandles.foldArguments(mh03, 2, mh02);
        // :: error: (methodhandles.foldarguments.type.return)
        MethodHandle mh22 = MethodHandles.foldArguments(mh03, 0, mh02);
        // :: error: (methodhandles.foldarguments.type.parameter)
        MethodHandle mh23 = MethodHandles.foldArguments(mh03, 0, mh05);

        // :: error: (methodhandles.foldarguments.pos.outofbounds)
        MethodHandles.foldArguments(mhUnknown, 0, mh00);
        // :: error: (methodhandles.foldarguments.pos.outofbounds)
        MethodHandles.foldArguments(mh00, iUnknown, mh00);
        // :: error: (methodhandles.foldarguments.pos.outofbounds)
        MethodHandles.foldArguments(mh00, 0, mhUnknown);
    }
}
