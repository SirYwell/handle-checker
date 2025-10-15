import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import org.checkerframework.checker.handles.qual.Signature;

class PermuteArgumentsTest {
    void testFilterArgumentsSimple(
        @Signature("()String") MethodHandle mh00,
        @Signature("(int)int") MethodHandle mh01,
        @Signature("(float,int,double)float") MethodHandle mh02
    ) throws Throwable {
        @Signature("()String") MethodHandle mh10 = MethodHandles.permuteArguments(mh00, mh00.type());
        @Signature("(int)int") MethodHandle mh11 = MethodHandles.permuteArguments(mh01, mh01.type(), 0);
        @Signature("(int,float,double)float") MethodHandle mh12 = MethodHandles.permuteArguments(
            mh02, MethodType.methodType(float.class, int.class, float.class, double.class), 1, 0, 2);
    }
}
