import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;

class BindToTest {
    void bindToObject1(@Signature("(Object)void") MethodHandle mh) {
        // we can bind to an Object
        @Signature("()void") MethodHandle res = mh.bindTo(new Object());
    }
    void bindToObject2(@Signature("(Object)void") MethodHandle mh) {
        // we can bind to an Integer (autoboxing)
        @Signature("()void") MethodHandle res = mh.bindTo(1);
    }
    void bindToInteger1(@Signature("(Integer)void") MethodHandle mh) {
        // trivial: Integer = Integer
        @Signature("()void") MethodHandle res = mh.bindTo(1);
    }
    void bindToInteger2(@Signature("(Integer)void") MethodHandle mh, Object o) {
        // cannot guarantee that o is an Integer
        // :: error: (methodhandles.bindto.incompatible)
        MethodHandle res = mh.bindTo(o);
    }
    void bindToInteger3(@Signature("(Integer)void") MethodHandle mh, Object o) {
        // cast to int ensures that o is an Integer
        @Signature("()void") MethodHandle res = mh.bindTo((int) o);
    }
    void bindToInteger3(@Signature("(Integer)void") MethodHandle mh, String s) {
        // guaranteed to fail at runtime
        // :: error: (methodhandles.bindto.incompatible)
        MethodHandle res = mh.bindTo(s);
    }

    void test(
        @Signature("(int)void") MethodHandle mh00,
        @Signature("()void") MethodHandle mh01,
        MethodHandle mhUnknown,
        String s
    ) {
        // :: error: (methodhandles.bindto.parameter.primitive)
        mh00.bindTo(0);
        // :: error: (methodhandles.bindto.parameter.none)
        mh01.bindTo("");

        // :: error: (methodhandles.bindto.incompatible)
        mhUnknown.bindTo(s);
    }
}