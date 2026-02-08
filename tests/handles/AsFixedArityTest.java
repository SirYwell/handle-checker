import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;

class AsFixedArityTest {

    void testAsFixedAritySimple(
       @Signature("(int...)int") MethodHandle mh00,
       @Signature("(int[])int") MethodHandle mh01,
       MethodHandle mhUnknown
    ) {
        @Signature("(int[])int") MethodHandle mh10 = mh00.asFixedArity();
        // :: error: (assignment.type.incompatible)
        @Signature("(int...)int") MethodHandle mh11 = mh00.asFixedArity();
        // :: error: (assignment.type.incompatible)
        @Signature("(int...)int") MethodHandle mh12 = mh01.asFixedArity();

        mhUnknown.asFixedArity();
    }
}
