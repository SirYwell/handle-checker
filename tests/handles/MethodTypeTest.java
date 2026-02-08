import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodType;

class MethodTypeTest {
  void testMethodTypeSimple(
      Class<?> cUnknown
  ) {
    @Signature("()void") MethodType mt00 = MethodType.methodType(void.class);
    @Signature("()int") MethodType mt01 = MethodType.methodType(int.class);
    @Signature("()Object") MethodType mt02 = MethodType.methodType(Object.class);
    @Signature("(int)void") MethodType mt10 = MethodType.methodType(void.class, int.class);
    // :: error: (methodtype.parameter.void)
    MethodType mt20 = MethodType.methodType(void.class, void.class);

    MethodType.methodType(cUnknown);
    // :: error: (methodtype.parameter.void)
    MethodType.methodType(void.class, cUnknown);
  }
}