import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodType;

class ChangeParameterTypeTest {
    void testChangeParameterTypeSimple(
        @Signature("(int)void") MethodType mt00,
        @Signature("()int") MethodType mt10,
        MethodType mtUnknown,
        Class<?> cUnknown
    ) {
        @Signature("(double)void") MethodType mt01 = mt00.changeParameterType(0, double.class);

        // :: error: (methodtype.changeparameter.void)
        MethodType mt02 = mt00.changeParameterType(0, void.class);

        // :: error: (methodtype.parameter.index)
        MethodType mt03 = mt00.changeParameterType(2, int.class);
        // :: error: (methodtype.parameter.index)
        MethodType mt04 = mt00.changeParameterType(-10, int.class);
        // :: error: (methodtype.parameter.index)
        MethodType mt11 = mt10.changeParameterType(0, int.class);

        // :: error: (methodtype.changeparameter.index.outofbounds)
        mtUnknown.changeParameterType(0, int.class);
        // :: error: (methodtype.changeparameter.void)
        mt00.changeParameterType(0, cUnknown);
    }
}