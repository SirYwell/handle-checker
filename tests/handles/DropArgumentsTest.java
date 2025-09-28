import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;
import java.io.IOException;

class DropArgumentsTest {
    void testDropArgumentsSimple(
        @Signature("()String") MethodHandle mh00,
        @Signature("(int)int") MethodHandle mh01,
        @Signature("(float,int,double)float") MethodHandle mh02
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
        // :: error: (methodtype.parameter.void)
        MethodHandle mh43 = MethodHandles.dropArguments(mh00, 0, void.class);
    }
}
