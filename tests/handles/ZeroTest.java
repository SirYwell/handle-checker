import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;

class ZeroTest {
    void testZeroSimple(
        Class<?> cUnknown
    ) {
        @Signature("()int") MethodHandle mh00 = MethodHandles.zero(int.class);
        @Signature("()Object") MethodHandle mh01 = MethodHandles.zero(Object.class);
        @Signature("()void") MethodHandle mh02 = MethodHandles.zero(void.class);
        @Signature("()Integer") MethodHandle mh03 = MethodHandles.zero(Integer.class);
        @Signature("()Void") MethodHandle mh04 = MethodHandles.zero(Void.class);
        // @Signature("()double") MethodHandle mh05 = MethodHandles.zero(Double.TYPE);

        MethodHandles.zero(cUnknown);
    }
}