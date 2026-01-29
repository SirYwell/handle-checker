import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import org.checkerframework.checker.handles.qual.Signature;

class AsTypeTest {
    void testAsTypeSimple(
        @Signature("(int)short") MethodHandle mh00,
        @Signature("(String)void") MethodHandle mh01,
        @Signature("(Object...)void") MethodHandle mh02,
        @Signature("(String...)void") MethodHandle mh03,
        @Signature("(int...)void") MethodHandle mh04,
        MethodHandle mhUnknown,
        MethodType mtUnknown
    ) {
        @Signature("(short)int") MethodHandle mh10 = mh00.asType(MethodType.methodType(int.class, short.class));
        @Signature("(int)Short") MethodHandle mh11 = mh00.asType(MethodType.methodType(Short.class, int.class));
        @Signature("(int)Number") MethodHandle mh12 = mh00.asType(MethodType.methodType(Number.class, int.class));
        @Signature("(int)Object") MethodHandle mh13 = mh00.asType(MethodType.methodType(Object.class, int.class));
        @Signature("(int)void") MethodHandle mh14 = mh00.asType(MethodType.methodType(void.class, int.class));
        @Signature("(Integer)short") MethodHandle mh15 = mh00.asType(MethodType.methodType(short.class, Integer.class));
        @Signature("(Object)short") MethodHandle mh16 = mh00.asType(MethodType.methodType(short.class, Object.class));
        @Signature("(byte)short") MethodHandle mh17 = mh00.asType(MethodType.methodType(short.class, byte.class));

        @Signature("(Object)short") MethodHandle mh20 = mh01.asType(MethodType.methodType(short.class, Object.class));
        @Signature("(String)Double") MethodHandle mh21 = mh01.asType(MethodType.methodType(Double.class, String.class));

        @Signature("(String,Integer)void") MethodHandle mh30 = mh02.asType(MethodType.methodType(void.class, String.class, Integer.class));
        @Signature("()void") MethodHandle mh31 = mh02.asType(MethodType.methodType(void.class));
        @Signature("(int[])void") MethodHandle mh32 = mh02.asType(MethodType.methodType(void.class, int[].class));
        @Signature("(int[])void") MethodHandle mh33 = mh03.asType(MethodType.methodType(void.class, int[].class));
        @Signature("(byte)void") MethodHandle mh34 = mh04.asType(MethodType.methodType(void.class, byte.class));
        @Signature("(Object)void") MethodHandle mh35 = mh04.asType(MethodType.methodType(void.class, Object.class));

        // :: error: (methodhandle.astype)
        MethodHandle mh50 = mh00.asType(MethodType.methodType(String.class, int.class));
        // :: error: (methodhandle.astype)
        MethodHandle mh51 = mh00.asType(MethodType.methodType(byte.class, int.class));
        // :: error: (methodhandle.astype)
        MethodHandle mh52 = mh00.asType(MethodType.methodType(short.class, long.class));
        // :: error: (methodhandle.astype)
        MethodHandle mh53 = mh01.asType(MethodType.methodType(void.class, long.class));
        // :: error: (methodhandle.astype)
        MethodHandle mh54 = mh00.asType(MethodType.methodType(void.class, String.class));
        // :: error: (methodhandle.astype)
        MethodHandle mh55 = mh04.asType(MethodType.methodType(void.class, float[].class));
        // :: error: (methodhandle.astype)
        MethodHandle mh60 = mh04.asType(MethodType.methodType(void.class, float.class));
        // :: error: (methodhandle.astype)
        MethodHandle mh61 = mh04.withVarargs(false).asType(MethodType.methodType(void.class, int.class));
        // :: error: (methodhandle.astype)
        MethodHandle mh62 = mh04.asType(MethodType.methodType(void.class, String.class));
        // :: error: (methodhandle.astype)
        MethodHandle mh70 = mh01.asType(MethodType.methodType(void.class));

        // :: error: (unknown.input)
        mhUnknown.asType(MethodType.methodType(void.class));
        // :: error: (unknown.input)
        mh00.asType(mtUnknown);
    }
}