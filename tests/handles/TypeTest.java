import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;

class TypeTest {
    void testTypeSimple(
        @Signature("(Object)void") MethodHandle mh00,
        @Signature("(int)int") MethodHandle mh01,
        @Signature("()double") MethodHandle mh02,
        MethodHandle mhUnknown
    ) throws Throwable {
        @Signature("(Object)void") MethodType mt00 = mh00.type();
        @Signature("(int)int") MethodType mt01 = mh01.type();
        @Signature("()double") MethodType mt02 = mh02.type();

        MethodType mt03 = mhUnknown.type();
    }
}
