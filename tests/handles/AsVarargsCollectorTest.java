import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;

class AsVarargsCollectorTest {

    void testAsVarargsCollectorSimple(
       @Signature("(int[])void") MethodHandle mh00,
       @Signature("(CharSequence[])void") MethodHandle mh01,
       @Signature("(String)void") MethodHandle mh02,
       @Signature("()void") MethodHandle mh03,
       MethodHandle mhUnknown,
       Class<?> cUnknown
    ) {
        @Signature("(int...)void") MethodHandle mh10 = mh00.asVarargsCollector(int[].class);
        @Signature("(CharSequence...)void") MethodHandle mh11 = mh01.asVarargsCollector(CharSequence[].class);
        @Signature("(String...)void") MethodHandle mh12 = mh01.asVarargsCollector(String[].class);

        // :: error: (methodhandles.asvarargscollector.type)
        MethodHandle mh20 = mh00.asVarargsCollector(Object[].class);
        // :: error: (methodhandles.asvarargscollector.type)
        MethodHandle mh21 = mh00.asVarargsCollector(float[].class);
        // :: error: (methodhandles.asvarargscollector.type)
        MethodHandle mh22 = mh00.asVarargsCollector(short[].class);
        // :: error: (methodhandles.asvarargscollector.type)
        MethodHandle mh23 = mh01.asVarargsCollector(Object[].class);
        // :: error: (methodhandles.expected.arraytype)
        MethodHandle mh24 = mh01.asVarargsCollector(Object.class);
        // :: error: (methodhandles.asvarargscollector.type)
        MethodHandle mh25 = mh02.asVarargsCollector(String[].class);

        // :: error: (methodhandles.asvarargscollector.parameter.count)
        MethodHandle mh30 = mh03.asVarargsCollector(Object[].class);

        // :: error: (methodhandles.asvarargscollector.type)
        mhUnknown.asVarargsCollector(Object[].class);
        // :: error: (methodhandles.expected.arraytype)
        mh00.asVarargsCollector(cUnknown);
    }
}
