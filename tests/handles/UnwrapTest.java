import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;

class UnwrapTest {
  void testUnwrapSimple(
      @Signature("(Integer)Void") MethodType mt00,
      @Signature("(String,Double,Void)Float") MethodType mt10,
      MethodType mtUnknown
  ) {
    @Signature("(int)void") MethodType mt01 = mt00.unwrap();
    @Signature("(String,double,Void)float") MethodType mt11 = mt10.unwrap();

    MethodType mt20 = mtUnknown.unwrap();
  }
}