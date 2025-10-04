import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;

class InsertArgumentsTest {
  void testInsertArgumentsSimple(
      @Signature("()void") MethodHandle mh00,
      @Signature("(int)int") MethodHandle mh01,
      @Signature("(int,float,String,CharSequence)int") MethodHandle mh02
  ) {
    @Signature("()void") MethodHandle mh10 = MethodHandles.insertArguments(mh00, 0);
    @Signature("()int") MethodHandle mh11 = MethodHandles.insertArguments(mh01, 0, 123);
    @Signature("(int,String,CharSequence)int") MethodHandle mh12 = MethodHandles.insertArguments(mh02, 1, 123);
    @Signature("(int,float)int") MethodHandle mh13 = MethodHandles.insertArguments(mh02, 2, "a", "b");

    // :: error: (methodhandles.insertarguments.pos.range)
    MethodHandle mh20 = MethodHandles.insertArguments(mh00, -1);
    // :: error: (methodhandles.insertarguments.pos.range)
    MethodHandle mh21 = MethodHandles.insertArguments(mh00, 0, 321);
    // :: error: (methodhandles.insertarguments.type.mismatch)
    MethodHandle mh22 = MethodHandles.insertArguments(mh01, 0, 321f);
  }
}