import java.lang.invoke.MethodHandle;

import de.sirywell.handlechecker.qual.Signature;

class MethodHandleCommonTest {

    void testSimple(
       @Signature("(int...)int") MethodHandle mh00,
       @Signature("(int[])int") MethodHandle mh01
    ) {
        @Signature("(int[])int") MethodHandle mh10 = mh00;
        // :: error: (assignment.type.incompatible)
        @Signature("(int...)int") MethodHandle mh11 = mh01;
    }
}
