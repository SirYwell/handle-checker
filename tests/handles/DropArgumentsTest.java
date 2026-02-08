import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

class DropArgumentsTest {
    void testDropArgumentsSimple(
        @Signature("()String") MethodHandle mh00,
        @Signature("(int)int") MethodHandle mh01,
        @Signature("(float,int,double)float") MethodHandle mh02,
        MethodHandle mhUnknown,
        Class<?> cUnknown,
        int iUnknown
    ) throws Throwable {
        @Signature("()String") MethodHandle mh10 = MethodHandles.dropArguments(mh00, 0);
        @Signature("(int)String") MethodHandle mh11 = MethodHandles.dropArguments(mh00, 0, int.class);
        @Signature("(int,double)String") MethodHandle mh12 = MethodHandles.dropArguments(mh00, 0, int.class, double.class);

        @Signature("(double,int)int") MethodHandle mh20 = MethodHandles.dropArguments(mh01, 0, double.class);
        @Signature("(int,double)int") MethodHandle mh21 = MethodHandles.dropArguments(mh01, 1, double.class);

        @Signature("(char,float,int,double)float") MethodHandle mh30 = MethodHandles.dropArguments(mh02, 0, char.class);
        @Signature("(float,char,int,double)float") MethodHandle mh31 = MethodHandles.dropArguments(mh02, 1, char.class);
        @Signature("(float,int,char,double)float") MethodHandle mh32 = MethodHandles.dropArguments(mh02, 2, char.class);
        @Signature("(float,int,double,char)float") MethodHandle mh33 = MethodHandles.dropArguments(mh02, 3, char.class);
        @Signature("(float,char,String,int,double)float") MethodHandle mh34 = MethodHandles.dropArguments(mh02, 1, char.class, String.class);

        // :: error: (methodtype.parameter.index)
        MethodHandle mh40 = MethodHandles.dropArguments(mh00, 1);
        // :: error: (methodtype.parameter.index)
        MethodHandle mh41 = MethodHandles.dropArguments(mh02, -1);
        // :: error: (methodtype.parameter.index)
        MethodHandle mh42 = MethodHandles.dropArguments(mh02, 4);
        // :: error: (disallowed.void)
        MethodHandle mh43 = MethodHandles.dropArguments(mh00, 0, void.class);

        // :: error: (methodtype.parameter.index.outofbounds)
        MethodHandles.dropArguments(mhUnknown, 0, int.class);
        // :: error: (methodtype.parameter.index.outofbounds)
        MethodHandles.dropArguments(mh01, iUnknown, int.class);
        // :: error: (disallowed.void)
        MethodHandles.dropArguments(mh01, 0, cUnknown);
        // :: error: (disallowed.void)
        MethodHandles.dropArguments(mh01, 0, int.class, cUnknown);
    }
}
