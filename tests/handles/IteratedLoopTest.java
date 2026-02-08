import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.util.Iterator;
import java.util.List;

class IteratedLoopTest {
    void test(
        @Signature("()void") MethodHandle mh00,
        @Signature("(Object)void") MethodHandle mh01,
        @Signature("(Object,int)void") MethodHandle mh02,
        @Signature("(Object,List)void") MethodHandle mh03,
        @Signature("(int,Object,List)int") MethodHandle mh04,
        @Signature("(int,Object)int") MethodHandle mh05,
        @Signature("(double)Iterator") MethodHandle mh06,
        @Signature("(int)int") MethodHandle mh07,
        @Signature("(long,Object)int") MethodHandle mh08,
        @Signature("(Object,int,double)void") MethodHandle mh09,
        @Signature("(int)Iterator") MethodHandle mh10,
        @Signature("(double)int") MethodHandle mh11,
        MethodHandle mhUnknown,
        List<?> import00,
        Iterator<?> import01
    ) {
        // TODO allow null
        // @Signature("(Iterable)void") MethodHandle mh30 = MethodHandles.iteratedLoop(null, null, mh01);
        // @Signature("(double)void") MethodHandle mh31 = MethodHandles.iteratedLoop(mh06, null, mh01);
        // TODO allow null error: (methodhandles.iteratedloop.body.parametertypes)
        MethodHandles.iteratedLoop(null, null, mh02);
        // TODO allow null error: (methodhandles.iteratedloop.body.parameters.missing)
        MethodHandles.iteratedLoop(null, null, mh00);
        // TODO allow null error: (methodhandles.iteratedloop.body.parameters.missing)
        MethodHandles.iteratedLoop(null, null, mh07);
        // TODO allow null error: (methodhandles.iteratedloop.ival.mismatch)
        MethodHandles.iteratedLoop(null, null, mh08);

        // TODO allow null
        // @Signature("(List)void") MethodHandle mh20 = MethodHandles.iteratedLoop(null, null, mh03);
        // @Signature("(List)int") MethodHandle mh21 = MethodHandles.iteratedLoop(null, null, mh04);
        // @Signature("(Iterable)int") MethodHandle mh22 = MethodHandles.iteratedLoop(null, null, mh05);
        // @Signature("(double)int") MethodHandle mh23 = MethodHandles.iteratedLoop(mh06, null, mh05);
        // @Signature("(int,double)void") MethodHandle mh24 = MethodHandles.iteratedLoop(mh10, null, mh09);
        @Signature("(int,double)void") MethodHandle mh25 = MethodHandles.iteratedLoop(mh10, mh00, mh09);
        @Signature("(double)int") MethodHandle mh26 = MethodHandles.iteratedLoop(mh06, mh11, mh05);

        // TODO allow null error: (methodhandles.iteratedloop.init.parametertypes)
        MethodHandles.iteratedLoop(null, mh03, mh05);
        // :: error: (methodhandles.iteratedloop.init.parametertypes)
        MethodHandles.iteratedLoop(mh10, mh03, mh09);

        // TODO allow null error: (methodhandles.iteratedloop.iterator.parametertypes)
        MethodHandles.iteratedLoop(mh06, null, mh09);

        // TODO allow null error: (methodhandles.iteratedloop.iterator.returntype)
        MethodHandles.iteratedLoop(mh00, null, mh05);

        // :: error: (methodhandles.iteratedloop.unknown)
        MethodHandles.iteratedLoop(mhUnknown, mh03, mh02);
        // :: error: (methodhandles.iteratedloop.unknown)
        MethodHandles.iteratedLoop(mh02, mhUnknown, mh02);
        // :: error: (methodhandles.iteratedloop.unknown)
        MethodHandles.iteratedLoop(mh02, mh03, mhUnknown);
    }
}
