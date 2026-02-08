import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

class CountedLoopTest {
    void testCountedLoopSimple(
        @Signature("()void") MethodHandle mh00,
        @Signature("(int)void") MethodHandle mh01,
        @Signature("()int") MethodHandle mh02,
        @Signature("(long)int") MethodHandle mh03,
        @Signature("(int,int,long)int") MethodHandle mh04,
        @Signature("(int,int)int") MethodHandle mh05,
        @Signature("(int,int,char)int") MethodHandle mh06,
        @Signature("(char)int") MethodHandle mh07,
        @Signature("(long)void") MethodHandle mh08,
        @Signature("(long,int)double") MethodHandle mh09,
        MethodHandle mhUnknown
    ) throws Throwable {
        @Signature("()void") MethodHandle mh10 = MethodHandles.countedLoop(mh02, mh00, mh01);
        @Signature("()void") MethodHandle mh11 = MethodHandles.countedLoop(mh02, mh02, mh00, mh01);
        @Signature("(long)int") MethodHandle mh12 = MethodHandles.countedLoop(mh02, mh03, mh02, mh04);
        @Signature("(long)int") MethodHandle mh13 = MethodHandles.countedLoop(mh02, mh03, mh02, mh05);
        // TODO allow null
        // @Signature("(long)int") MethodHandle mh14 = MethodHandles.countedLoop(mh03, null, mh05);
        // @Signature("(long)int") MethodHandle mh15 = MethodHandles.countedLoop(mh03, mh03, null, mh05);
        // TODO allow null error: (methodhandles.countedloop.parameters.effid)
        MethodHandle mh20 = MethodHandles.countedLoop(mh06, mh06, null, mh04);
        // TODO allow null error: (methodhandles.countedloop.parameters.effid)
        MethodHandle mh21 = MethodHandles.countedLoop(mh07, mh02, null, mh04);
        // TODO allow null error: (methodhandles.countedloop.parameters.effid)
        MethodHandle mh22 = MethodHandles.countedLoop(mh02, mh07, null, mh04);

        // TODO allow null error: (methodhandles.countedloop.parameters.missing)
        MethodHandle mh30 = MethodHandles.countedLoop(mh02, mh02, null, mh02);
        // TODO allow null error: (methodhandles.countedloop.parameters.missing)
        MethodHandle mh31 = MethodHandles.countedLoop(mh02, mh02, null, mh03);

        // TODO allow null error: (methodhandles.countedloop.parameters.induction)
        MethodHandle mh40 = MethodHandles.countedLoop(mh02, mh02, null, mh08);

        // TODO allow null error: (methodhandles.countedloop.range.type)
        MethodHandle mh50 = MethodHandles.countedLoop(mh00, null, mh01);
        // TODO allow null error: (methodhandles.countedloop.range.type)
        MethodHandle mh51 = MethodHandles.countedLoop(mh02, mh00, null, mh01);

        // TODO allow null error: (methodhandles.countedloop.return.parameter)
        MethodHandle mh60 = MethodHandles.countedLoop(mh02, mh02, null, mh09);

        // :: error: (methodhandles.countedloop.parameters.effid)
        MethodHandles.countedLoop(mhUnknown, mh03, mh02, mh04);
        // :: error: (methodhandles.countedloop.parameters.effid)
        MethodHandles.countedLoop(mh02, mhUnknown, mh02, mh04);
        // :: error: (methodhandles.countedloop.parameters.effid)
        MethodHandles.countedLoop(mh02, mh03, mhUnknown, mh04);
        // :: error: (methodhandles.countedloop.parameters.effid)
        MethodHandles.countedLoop(mh02, mh03, mh02, mhUnknown);
    }
}
