import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;
import java.io.IOException;

class DropReturnTest {
    void testDropReturnSimple(
        @Signature("()String") MethodHandle mh00,
        @Signature("(int)int") MethodHandle mh01,
        @Signature("(float,int,double)float") MethodHandle mh02,
        @Signature("(float,int)void") MethodHandle mh03,
        MethodHandle mhUnknown
    ) throws Throwable {
        @Signature("()void") MethodHandle mh10 = MethodHandles.dropReturn(mh00);
        @Signature("(int)void") MethodHandle mh11 = MethodHandles.dropReturn(mh01);
        @Signature("(float,int,double)void") MethodHandle mh12 = MethodHandles.dropReturn(mh02);
        @Signature("(float,int)void") MethodHandle mh13 = MethodHandles.dropReturn(mh03);

        MethodHandles.dropReturn(mhUnknown);
    }
}
