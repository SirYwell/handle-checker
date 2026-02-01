import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;

import org.checkerframework.checker.handles.qual.Accessor;
import org.checkerframework.checker.handles.qual.Signature;

class ToMethodHandleTest {
    void testToMethodHandleSimple(
        @Accessor("(;String)") VarHandle vh00,
        @Accessor("(float,int,double;float)") VarHandle vh01,
        VarHandle vhUnknown,
        VarHandle.AccessMode amUnknown
    ) throws Throwable {
        @Signature("()String") MethodHandle mt00 = vh00.toMethodHandle(VarHandle.AccessMode.GET);
        @Signature("(String)void") MethodHandle mt01 = vh00.toMethodHandle(VarHandle.AccessMode.SET);
        @Signature("(String)String") MethodHandle mt02 = vh00.toMethodHandle(VarHandle.AccessMode.GET_AND_SET);
        @Signature("(String,String)boolean") MethodHandle mt03 =
            vh00.toMethodHandle(VarHandle.AccessMode.COMPARE_AND_SET);
        @Signature("(String,String)String") MethodHandle mt04 =
            vh00.toMethodHandle(VarHandle.AccessMode.COMPARE_AND_EXCHANGE);

        @Signature("(float,int,double)float") MethodHandle mt10 = vh01.toMethodHandle(VarHandle.AccessMode.GET_VOLATILE);
        @Signature("(float,int,double,float)void") MethodHandle mt11 =
            vh01.toMethodHandle(VarHandle.AccessMode.SET_OPAQUE);
        @Signature("(float,int,double,float)float") MethodHandle mt12 =
            vh01.toMethodHandle(VarHandle.AccessMode.GET_AND_ADD);
        @Signature("(float,int,double,float,float)boolean") MethodHandle mt13 =
            vh01.toMethodHandle(VarHandle.AccessMode.WEAK_COMPARE_AND_SET_PLAIN);
        @Signature("(float,int,double,float,float)float") MethodHandle mt14 =
            vh01.toMethodHandle(VarHandle.AccessMode.COMPARE_AND_EXCHANGE_RELEASE);

        // :: error: (unknown.input)
        vhUnknown.toMethodHandle(VarHandle.AccessMode.GET);

        vh00.toMethodHandle(amUnknown);
    }
}
