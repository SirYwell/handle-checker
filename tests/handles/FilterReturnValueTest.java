import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

class FilterReturnValueTest {
    void testFilterReturnValueSimple(
        @Signature("()String") MethodHandle mh00,
        @Signature("(int)int") MethodHandle mh01,
        @Signature("(float,int,double)float") MethodHandle mh02,
        @Signature("(String)void") MethodHandle mh03,
        @Signature("(float)void") MethodHandle mh04,
        MethodHandle mhUnknown
    ) throws Throwable {
        @Signature("()void") MethodHandle mh10 = MethodHandles.filterReturnValue(mh00, mh03);
        @Signature("(float)String") MethodHandle mh11 = MethodHandles.filterReturnValue(mh04, mh00);
        @Signature("(int)int") MethodHandle mh12 = MethodHandles.filterReturnValue(mh01, mh01);

        // :: error: (methodhandles.filterreturnvalue.type.mismatch)
        MethodHandle mh20 = MethodHandles.filterReturnValue(mh00, mh01);
        // :: error: (methodhandles.filterreturnvalue.noarg)
        MethodHandle mh21 = MethodHandles.filterReturnValue(mh00, mh00);
        // :: error: (methodhandles.filterreturnvalue.type.mismatch)
        MethodHandle mh22 = MethodHandles.filterReturnValue(mh04, mh01);
        // :: error: (methodhandles.filterreturnvalue.parameter.count)
        MethodHandle mh23 = MethodHandles.filterReturnValue(mh00, mh02);

        // :: error: (methodhandles.filterreturnvalue.type.mismatch)
        MethodHandles.filterReturnValue(mhUnknown, mh01);
        // :: error: (methodhandles.filterreturnvalue.type.mismatch)
        MethodHandles.filterReturnValue(mh00, mhUnknown);
    }
}
