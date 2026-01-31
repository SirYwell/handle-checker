import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;

class EmptyTest {
  void testEmptySimple(
      @Signature("()void") MethodType mt00,
      @Signature("(int)int") MethodType mt01,
      @Signature("(String,float)double") MethodType mt02,
      MethodType mtUnknown
  ) {
    @Signature("()void") MethodHandle mh00 = MethodHandles.empty(mt00);
    @Signature("(int)int") MethodHandle mh01 = MethodHandles.empty(mt01);
    @Signature("(String,float)double") MethodHandle mh02 = MethodHandles.empty(mt02);

    MethodHandles.empty(mtUnknown);
  }
}