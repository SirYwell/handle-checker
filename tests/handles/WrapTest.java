import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;

class WrapTest {
  void testWrapSimple(
      @Signature("(int)void") MethodType mt00,
      @Signature("(String,double)float") MethodType mt10,
      MethodType mtUnknown
  ) {
    @Signature("(Integer)Void") MethodType mt01 = mt00.wrap();
    @Signature("(String,Double)Float") MethodType mt11 = mt10.wrap();

    mtUnknown.wrap();
  }
}