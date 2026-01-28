import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

import org.checkerframework.checker.handles.qual.Accessor;
import org.checkerframework.checker.handles.qual.Signature;

class AccessModeInvokeTest {
    void testAccessModeInvokeSimple(
        @Accessor("(;char)") VarHandle vh00,
        @Accessor("(int;char)") VarHandle vh01,
        @Accessor("(;int)") VarHandle vh02,
        @Accessor("~(int;char)") VarHandle vh03,
        VarHandle vhUnknown,
        @Signature("()void") MethodHandle mh00,
        @Signature("(int)void") MethodHandle mh01,
        @Signature("()int") MethodHandle mh02
    ) throws Throwable {
        char _a = (char) vh00.get();
        // : error: (methodhandles.invokeexact.parameter.count)
        // char _b = (char) vh00.get(321); TODO
        // :: error: (methodhandles.invokeexact.return.type)
        String _c = (String) vh00.get();

        // char _d = (char) vh01.get(123); TODO
        // :: error: (methodhandles.invokeexact.parameter.count)
        char _e = (char) vh01.get();
        // :: error: (methodhandles.invokeexact.parameter.type)
        char _f = (char) vh01.get("a");

        // vh00.set('a'); TODO
        // :: error: (methodhandles.invokeexact.parameter.count)
        vh00.set('a', 'b');
        // :: error: (methodhandles.invokeexact.parameter.count)
        vh00.set("x", 'a');

        vh01.set(123, 'a');
        // : error: (methodhandles.invokeexact.parameter.count)
        // vh01.set('a'); TODO
        // :: error: (methodhandles.invokeexact.parameter.type)
        vh01.set("x", 'a');

        // :: error: (methodhandle.astype)
        // :: error: (methodhandles.invokeexact.unknown.target)
        vh03.getAndBitwiseOr(123, 321);
        vh03.getAndBitwiseOr(123, (char) 321);
        // :: error: (methodhandles.invokeexact.return.type)
        vh01.getAndBitwiseOr(123, (char) 321);

        // :: error: (methodhandles.invokeexact.unknown.target)
        vhUnknown.get();
    }
}
