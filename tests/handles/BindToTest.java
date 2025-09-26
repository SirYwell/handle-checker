import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;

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
        // :: error: (assignment.type.incompatible)
        @Signature("()void") MethodHandle res = mh.bindTo(o);
    }
    void bindToInteger3(@Signature("(Integer)void") MethodHandle mh, Object o) {
        // cast to int ensures that o is an Integer
        @Signature("()void") MethodHandle res = mh.bindTo((int) o);
    }
    void bindToInteger3(@Signature("(Integer)void") MethodHandle mh, String s) {
        // guaranteed to fail at runtime
        // :: error: (assignment.type.incompatible)
        @Signature("()void") MethodHandle res = mh.bindTo(s);
    }
}