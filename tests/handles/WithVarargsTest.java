import java.lang.invoke.MethodHandle;

import org.checkerframework.checker.handles.qual.Signature;

class WithVarargsTest {

    void testWithVarargsSimple(
        @Signature("(int[])void") MethodHandle mh00,
        @Signature("(CharSequence[])void") MethodHandle mh01,
        @Signature("(String)void") MethodHandle mh02,
        @Signature("()void") MethodHandle mh03,
        MethodHandle mhUnknown
    ) {
        @Signature("(int...)void") MethodHandle mh10 = mh00.withVarargs(true);
        @Signature("(CharSequence...)void") MethodHandle mh11 = mh01.withVarargs(true);
        @Signature("(CharSequence...)void") MethodHandle mh12 = mh11.withVarargs(true);

        @Signature("(int[])void") MethodHandle mh20 = mh00.withVarargs(false);
        @Signature("(int[])void") MethodHandle mh21 = mh10.withVarargs(false);

        @Signature("(String)void") MethodHandle mh30 = mh02.withVarargs(false);
        @Signature("()void") MethodHandle mh31 = mh03.withVarargs(false);

        // :: error: (methodhandles.asvarargscollector.array)
        MethodHandle mh40 = mh02.withVarargs(true);
        // :: error: (methodhandles.withvarargs.noarg)
        MethodHandle mh41 = mh03.withVarargs(true);

        // :: error: (unknown.input)
        mhUnknown.withVarargs(true);
        // :: error: (unknown.input)
        mhUnknown.withVarargs(false);
    }
}
