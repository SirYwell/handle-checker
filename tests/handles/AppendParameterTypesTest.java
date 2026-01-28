import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;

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

    // :: error: (unknown.input)
    mtUnknown.appendParameterTypes(int.class);
    // :: error: (unknown.input)
    mt00.appendParameterTypes(cUnknown);
  }
}