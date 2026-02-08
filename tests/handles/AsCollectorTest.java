import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;

class AsCollectorTest {

    void testAsCollectorSimple(
       @Signature("(Object[])void") MethodHandle mh00,
       @Signature("(int[])void") MethodHandle mh01,
       @Signature("(float[],int[],String[])void") MethodHandle mh02,
       @Signature("(Object)void") MethodHandle mh03,
       MethodHandle mhUnknown,
       int iUnknown,
       Class<?> cUnknown
    ) {
        @Signature("()void") MethodHandle mh10 = mh01.asCollector(int[].class, 0);
        @Signature("(int)void") MethodHandle mh11 = mh01.asCollector(int[].class, 1);
        @Signature("(int,int)void") MethodHandle mh12 = mh01.asCollector(int[].class, 2);

        @Signature("()void") MethodHandle mh20 = mh00.asCollector(Object[].class, 0);
        @Signature("()void") MethodHandle mh21 = mh00.asCollector(String[].class, 0);
        @Signature("(String)void") MethodHandle mh22 = mh00.asCollector(String[].class, 1);
        @Signature("(String,String,String)void") MethodHandle mh23 = mh00.asCollector(String[].class, 3);

        @Signature("(float[],String[])void") MethodHandle mh30 = mh02.asCollector(1, int[].class, 0);
        @Signature("(float[],int,String[])void") MethodHandle mh31 = mh02.asCollector(1, int[].class, 1);

        @Signature("(String)void") MethodHandle mh40 = mh03.asCollector(String[].class, 1);
        @Signature("(float,float)void") MethodHandle mh41 = mh03.asCollector(float[].class, 2);

        // :: error: (methodhandles.expected.arraytype)
        MethodHandle mh50 = mh00.asCollector(Object.class, 0);
        // :: error: (methodhandle.ascollector.length.outofbounds)
        MethodHandle mh51 = mh00.asCollector(Object[].class, -1);
        // :: error: (methodhandle.ascollector.pos.outofbounds)
        MethodHandle mh52 = mh00.asCollector(1, Object[].class, 0);
        // :: error: (methodhandle.ascollector.pos.outofbounds)
        MethodHandle mh53 = mh00.asCollector(-1, Object[].class, 0);
        // :: error: (methodhandle.ascollector.pos.outofbounds)
        MethodHandle mh54 = mh02.asCollector(3, String[].class, 0);

        // :: error: (methodhandle.ascollector.trailing.array)
        mhUnknown.asCollector(0, int[].class, 0);
        // :: error: (methodhandle.ascollector.pos.outofbounds)
        mh00.asCollector(iUnknown, Object[].class, 0);
        // :: error: (methodhandle.ascollector.length.outofbounds)
        mh00.asCollector(0, Object[].class, iUnknown);
        // :: error: (methodhandles.expected.arraytype)
        mh00.asCollector(0, cUnknown, 0);

        // TODO more depends on actual specification/implementation mismatch
    }
}
