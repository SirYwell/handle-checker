import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodType;

class AppendParameterTypesTest {
  void testAppendParameterTypesSimple(
      @Signature("(int)void") MethodType mt00,
      MethodType mtUnknown,
      Class<?> cUnknown
  ) {
    @Signature("(int,double,int)void") MethodType mt01 = mt00.appendParameterTypes(double.class, int.class);
    @Signature("(int)void") MethodType mt02 = mt00.appendParameterTypes();

    // :: error: (methodtype.parameter.void)
    MethodType mt10 = mt00.appendParameterTypes(void.class);

    mtUnknown.appendParameterTypes(int.class);
    // :: error: (methodtype.parameter.void)
    mt00.appendParameterTypes(cUnknown);
  }
}