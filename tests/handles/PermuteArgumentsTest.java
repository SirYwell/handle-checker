import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

class PermuteArgumentsTest {
    void testFilterArgumentsSimple(
        @Signature("()String") MethodHandle mh00,
        @Signature("(int)int") MethodHandle mh01,
        @Signature("(float,int,double)float") MethodHandle mh02,
        @Signature("(float,int,float)float") MethodHandle mh03,
        MethodHandle mhUnknown,
        MethodType mtUnknown,
        int iUnknown
    ) throws Throwable {
        @Signature("()String") MethodHandle mh10 = MethodHandles.permuteArguments(mh00, mh00.type());
        @Signature("(int)int") MethodHandle mh11 = MethodHandles.permuteArguments(mh01, mh01.type(), 0);
        @Signature("(int,float,double)float") MethodHandle mh12 = MethodHandles.permuteArguments(
            mh02, MethodType.methodType(float.class, int.class, float.class, double.class), 1, 0, 2);

        @Signature("(int,float)float") MethodHandle mh13 = MethodHandles.permuteArguments(mh03, MethodType.methodType(float.class, int.class, float.class), 1, 0, 1);
        // :: error: (methodhandles.permute.reorder.size.mismatch)
        MethodHandle mh50 = MethodHandles.permuteArguments(mh03, MethodType.methodType(float.class, int.class, float.class), 1, 0);
        // :: error: (methodhandles.permute.reorder.size.mismatch)
        MethodHandle mh51 = MethodHandles.permuteArguments(mh03, MethodType.methodType(float.class, int.class, float.class), 1, 0, 0, 0);
        // :: error: (methodhandles.permute.return.type)
        MethodHandle mh52 = MethodHandles.permuteArguments(mh00, MethodType.methodType(int.class));
        // :: error: (methodhandles.permute.incoming.bounds)
        MethodHandle mh53 = MethodHandles.permuteArguments(mh03, MethodType.methodType(float.class, int.class, float.class), -1, 0, 1);
        // :: error: (methodhandles.permute.incoming.bounds)
        MethodHandle mh54 = MethodHandles.permuteArguments(mh03, MethodType.methodType(float.class, int.class, float.class), 2, 0, 1);
        // :: error: (methodhandles.permute.type.mismatch)
        MethodHandle mh55 = MethodHandles.permuteArguments(mh03, MethodType.methodType(float.class, int.class, float.class), 1, 1, 1);

        // :: error: (methodhandles.permute.type.mismatch)
        MethodHandles.permuteArguments(mhUnknown, MethodType.methodType(void.class, int.class), 0);
        // :: error: (methodhandles.permute.type.mismatch)
        MethodHandles.permuteArguments(mh00, mtUnknown);
        // :: error: (methodhandles.permute.type.mismatch)
        MethodHandles.permuteArguments(mh01, mh01.type(), iUnknown);
    }
}
