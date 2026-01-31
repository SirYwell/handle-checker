import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;

class EraseTest {
  void testEraseSimple(
      @Signature("(int)void") MethodType mt00,
      @Signature("(String)CharSequence") MethodType mt10,
      MethodType mtUnknown
  ) {
    @Signature("(int)void") MethodType mt01 = mt00.erase();
    @Signature("(Object)Object") MethodType mt11 = mt10.erase();

    mtUnknown.erase();
  }
}