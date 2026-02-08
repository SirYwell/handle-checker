import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;

class AsSpreaderTest {

    void testAsSpreaderSimple(
       @Signature("(String)void") MethodHandle mh00,
       @Signature("(String,String)void") MethodHandle mh01,
       @Signature("(String,int,int,Float)void") MethodHandle mh02,
       @Signature("()void") MethodHandle mh03,
       MethodHandle mhUnknown,
       int iUnknown,
       Class<?> cUnknown
    ) {
        @Signature("(String,String[])void") MethodHandle mh10 = mh00.asSpreader(String[].class, 0);
        @Signature("(String[])void") MethodHandle mh11 = mh00.asSpreader(String[].class, 1);
        @Signature("(String[])void") MethodHandle mh12 = mh01.asSpreader(String[].class, 2);
        @Signature("(String[])void") MethodHandle mh13 = mh03.asSpreader(String[].class, 0);

        @Signature("(String,Object[])void") MethodHandle mh20 = mh00.asSpreader(Object[].class, 0);
        @Signature("(Object[])void") MethodHandle mh21 = mh00.asSpreader(Object[].class, 1);

        @Signature("(String,int[],Float)void") MethodHandle mh30 = mh02.asSpreader(1, int[].class, 2);
        @Signature("(String,int,double[],int,Float)void") MethodHandle mh31 = mh02.asSpreader(2, double[].class, 0);
        @Signature("(Object[])void") MethodHandle mh32 = mh02.asSpreader(0, Object[].class, 4);
        @Signature("(Object[],String)void") MethodHandle mh33 = mh00.asSpreader(0, Object[].class, 0);

        // :: error: (methodhandles.expected.arraytype)
        MethodHandle mh50 = mh00.asSpreader(Object.class, 0);
        // :: error: (methodhandle.asspreader.pos.outofbounds)
        MethodHandle mh51 = mh00.asSpreader(Object[].class, -1);
        // :: error: (methodhandle.asspreader.pos.outofbounds)
        MethodHandle mh52 = mh00.asSpreader(2, Object[].class, 0);
        // :: error: (methodhandle.asspreader.pos.outofbounds)
        MethodHandle mh53 = mh00.asSpreader(-1, Object[].class, 0);
        // :: error: (methodhandle.asspreader.pos.outofbounds)
        MethodHandle mh54 = mh03.asSpreader(int[].class, 1);

        // :: error: (methodhandle.asspreader.length.outofbounds)
        mhUnknown.asSpreader(int[].class, 2);
        // :: error: (methodhandles.expected.arraytype)
        mh03.asSpreader(cUnknown, 0);
        // :: error: (methodhandle.asspreader.length.outofbounds)
        mh03.asSpreader(int[].class, iUnknown);
    }
}
