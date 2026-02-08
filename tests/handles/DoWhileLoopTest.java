import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

class DoWhileLoopTest {
    void testDoWhileLoopSimple(
        @Signature("()void") MethodHandle mh00,
        @Signature("()boolean") MethodHandle mh01,
        @Signature("()int") MethodHandle mh02,
        @Signature("(int)int") MethodHandle mh03,
        @Signature("(int)boolean") MethodHandle mh04,
        @Signature("(int)float") MethodHandle mh05,
        @Signature("(float,int,double)float") MethodHandle mh06,
        @Signature("(float,int,double)boolean") MethodHandle mh07,
        @Signature("(float,int,double,char)boolean") MethodHandle mh08,
        MethodHandle mhUnknown
    ) throws Throwable {
        @Signature("()void") MethodHandle mh10 = MethodHandles.doWhileLoop(mh00, mh00, mh01);
        @Signature("()int") MethodHandle mh11 = MethodHandles.doWhileLoop(mh02, mh03, mh01);
        @Signature("()int") MethodHandle mh12 = MethodHandles.doWhileLoop(mh02, mh03, mh04);
        @Signature("()int") MethodHandle mh13 = MethodHandles.doWhileLoop(mh02, mh03, mh04);
        @Signature("(int,double)float") MethodHandle mh14 = MethodHandles.doWhileLoop(mh05, mh06, mh07);
        // TODO allow null
        // @Signature("(int,double)float") MethodHandle mh15 = MethodHandles.doWhileLoop(null, mh06, mh07);

        // :: error: (methodhandles.countedloop.return.parameter)
        MethodHandle mh20 = MethodHandles.doWhileLoop(mh06, mh05, mh07);
        // :: error: (methodhandles.countedloop.parameters.effid)
        MethodHandle mh30 = MethodHandles.doWhileLoop(mh05, mh06, mh08);
        // :: error: (methodhandles.countedloop.parameters.missing)
        MethodHandle mh40 = MethodHandles.doWhileLoop(mh05, mh01, mh01);
        // :: error: (methodhandles.countedloop.pred.type)
        MethodHandle mh50 = MethodHandles.doWhileLoop(mh00, mh00, mh02);

        // :: error: (methodhandles.dowhileloop.parameters.effid)
        MethodHandles.doWhileLoop(mhUnknown, mh00, mh01);
        // :: error: (methodhandles.dowhileloop.parameters.effid)
        MethodHandles.doWhileLoop(mh00, mhUnknown, mh01);
        // :: error: (methodhandles.dowhileloop.parameters.effid)
        MethodHandles.doWhileLoop(mh00, mh00, mhUnknown);
    }
}
