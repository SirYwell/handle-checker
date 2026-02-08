import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodType;

class InsertParameterTypesTest {
    void testInsertParameterTypesSimple(
        @Signature("(int)void") MethodType mt00,
        @Signature("(double,float)int") MethodType mt10,
        MethodType mtUnknown,
        int iUnknown,
        Class<?> cUnknown
    ) {
        @Signature("(double,int)void") MethodType mt01 = mt00.insertParameterTypes(0, double.class);
        @Signature("(double,float,int)void") MethodType mt02 = mt00.insertParameterTypes(0, double.class, float.class);
        @Signature("(int,double,float)void") MethodType mt03 = mt00.insertParameterTypes(1, double.class, float.class);

        // :: error: (disallowed.void)
        MethodType mt04 = mt00.insertParameterTypes(0, void.class);

        // :: error: (methodtype.parameter.index)
        MethodType mt05 = mt00.insertParameterTypes(2, int.class);
        // :: error: (methodtype.parameter.index)
        MethodType mt06 = mt00.insertParameterTypes(-10, int.class);

        @Signature("(double,int,float)int") MethodType mt11 = mt10.insertParameterTypes(1, int.class);
        @Signature("(double,int,String,float)int") MethodType mt12 = mt10.insertParameterTypes(1, int.class, String.class);
        @Signature("(double,float,int,String)int") MethodType mt13 = mt10.insertParameterTypes(2, int.class, String.class);

        // :: error: (methodtype.parameter.index.outofbounds)
        mtUnknown.insertParameterTypes(0, int.class);
        // :: error: (methodtype.parameter.index.outofbounds)
        mt00.insertParameterTypes(iUnknown, int.class);
        // :: error: (disallowed.void)
        mt00.insertParameterTypes(0, cUnknown);
    }
}