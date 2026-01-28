import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;

import org.checkerframework.checker.handles.qual.Accessor;
import org.checkerframework.checker.handles.qual.Signature;

class AccessModeTypeTest {
    void testAccessModeTypeSimple(
        @Accessor("(;String)") VarHandle vh00,
        @Accessor("(float,int,double;float)") VarHandle vh01,
        VarHandle vhUnknown,
        VarHandle.AccessMode amUnknown
    ) throws Throwable {
        @Signature("()String") MethodType mt00 = vh00.accessModeType(VarHandle.AccessMode.GET);
        @Signature("(String)void") MethodType mt01 = vh00.accessModeType(VarHandle.AccessMode.SET);
        @Signature("(String)String") MethodType mt02 = vh00.accessModeType(VarHandle.AccessMode.GET_AND_SET);
        @Signature("(String,String)boolean") MethodType mt03 =
            vh00.accessModeType(VarHandle.AccessMode.COMPARE_AND_SET);
        @Signature("(String,String)String") MethodType mt04 =
            vh00.accessModeType(VarHandle.AccessMode.COMPARE_AND_EXCHANGE);

        @Signature("(float,int,double)float") MethodType mt10 = vh01.accessModeType(VarHandle.AccessMode.GET_VOLATILE);
        @Signature("(float,int,double,float)void") MethodType mt11 =
            vh01.accessModeType(VarHandle.AccessMode.SET_OPAQUE);
        @Signature("(float,int,double,float)float") MethodType mt12 =
            vh01.accessModeType(VarHandle.AccessMode.GET_AND_ADD);
        @Signature("(float,int,double,float,float)boolean") MethodType mt13 =
            vh01.accessModeType(VarHandle.AccessMode.WEAK_COMPARE_AND_SET_PLAIN);
        @Signature("(float,int,double,float,float)float") MethodType mt14 =
            vh01.accessModeType(VarHandle.AccessMode.COMPARE_AND_EXCHANGE_RELEASE);

        // :: error: (unknown.input)
        vhUnknown.accessModeType(VarHandle.AccessMode.COMPARE_AND_EXCHANGE);
        // :: error: (unknown.input)
        vh00.accessModeType(amUnknown);
    }
}
