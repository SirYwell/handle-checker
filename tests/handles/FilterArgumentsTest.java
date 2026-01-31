import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;
import java.io.IOException;

class FilterArgumentsTest {
    void testFilterArgumentsSimple(
        @Signature("()String") MethodHandle mh00,
        @Signature("(int)int") MethodHandle mh01,
        @Signature("(float,int,double)float") MethodHandle mh02,
        @Signature("(float)int") MethodHandle mh03,
        @Signature("(float)void") MethodHandle mh04,
        MethodHandle mhUnknown,
        int iUnknown
    ) throws Throwable {
        @Signature("()String") MethodHandle mh10 = MethodHandles.filterArguments(mh00, 0);
        @Signature("(int)int") MethodHandle mh11 = MethodHandles.filterArguments(mh01, 0, (MethodHandle) null);
        @Signature("(float)int") MethodHandle mh12 = MethodHandles.filterArguments(mh01, 0, mh03);

        // :: error: (methodhandles.filterarguments.pos.range)
        MethodHandle mh20 = MethodHandles.filterArguments(mh00, 0, (MethodHandle) null);
        // :: error: (methodhandles.filterarguments.pos.range)
        MethodHandle mh21 = MethodHandles.filterArguments(mh00, 0, mh01);
        // :: error: (methodhandles.filterarguments.parameter.count)
        MethodHandle mh30 = MethodHandles.filterArguments(mh01, 0, mh00);
        // :: error: (methodhandles.filterarguments.return.void)
        MethodHandle mh40 = MethodHandles.filterArguments(mh01, 0, mh04);
        // :: error: (methodhandles.filterarguments.type.mismatch)
        MethodHandle mh50 = MethodHandles.filterArguments(mh02, 0, mh01);
        @Signature("(float,int,double)float") MethodHandle mh51 = MethodHandles.filterArguments(mh02, 1, mh01, null);
        @Signature("(float,int,double)float") MethodHandle mh52 = MethodHandles.filterArguments(mh02, 0, null, mh01, null);
        // :: error: (methodhandles.filterarguments.type.mismatch)
        MethodHandle mh53 = MethodHandles.filterArguments(mh02, 1, null, mh01);

        // :: error: (unknown.input)
        MethodHandles.filterArguments(mhUnknown, 0);
        // :: error: (unknown.input)
        MethodHandles.filterArguments(mh00, iUnknown);
        // :: error: (unknown.input)
        MethodHandles.filterArguments(mh01, 0, mhUnknown);

    }
}
