import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;

class ChangeReturnTypeTest {
  void testChangeReturnTypeSimple(
      @Signature("(int)void") MethodType mt00,
      @Signature("()int") MethodType mt10,
      MethodType mtUnknown,
      Class<?> cUnknown
  ) {
    @Signature("(int)double") MethodType mt01 = mt00.changeReturnType(double.class);
    @Signature("(int)void") MethodType mt02 = mt00.changeReturnType(void.class);


    @Signature("()int") MethodType mt11 = mt10.changeReturnType(int.class);
    @Signature("()void") MethodType mt12 = mt10.changeReturnType(void.class);
    @Signature("()double") MethodType mt13 = mt10.changeReturnType(double.class);

    mtUnknown.changeReturnType(int.class);
    mt00.changeReturnType(cUnknown);
  }
}