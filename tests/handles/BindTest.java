import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

class BindTest {
    void testSimple() throws Throwable {
        @Signature("(int)void") MethodHandle mh00 = MethodHandles.lookup()
                .bind(System.out, "println", MethodType.methodType(void.class, int.class));
    }
}