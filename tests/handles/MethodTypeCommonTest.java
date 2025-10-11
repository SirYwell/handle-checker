import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;

import org.checkerframework.checker.handles.qual.Signature;

class MethodTypeCommonTest {

    void testSimple(
       @Signature("(int...)int") MethodHandle mh00,
       @Signature("(int[])int") MethodHandle mh01
    ) {
        @Signature("(int[])int") MethodType mt10 = mh00.type();
        // :: error: (methodtype.varargs)
        @Signature("(int...)int") MethodType mt11 = mh00.type();
    }
}
