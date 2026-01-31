import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;

class GenericTest {
  void testGenericSimple(
      @Signature("(int)void") MethodType mt00,
      @Signature("(String,double)CharSequence") MethodType mt10,
      MethodType mtUnknown
  ) {
    @Signature("(Object)Object") MethodType mt01 = mt00.generic();
    @Signature("(Object,Object)Object") MethodType mt11 = mt10.generic();

    mtUnknown.generic();
  }
}