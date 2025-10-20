import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

import org.checkerframework.checker.handles.qual.Accessor;
import org.checkerframework.checker.handles.qual.Signature;

public class TypeParsingTest {

    void test(
        @Signature("()Inner") MethodHandle mh00
    ) {
        @Signature("()Inner") MethodHandle mh01 = mh00;
        MethodHandle mh02 = MethodHandles.dropReturn(mh00);
    }

    static class Inner {
    }
}
