import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

class ConstantTest {
  void testConstantSimple(
      Class<?> cUnknown
  ) {
    @Signature("()int") MethodHandle mh00 = MethodHandles.constant(int.class, 1);
    @Signature("()Object") MethodHandle mh01 = MethodHandles.constant(Object.class, "Hello, World!");
    @Signature("()Object") MethodHandle mh02 = MethodHandles.constant(Object.class, 1);
    @Signature("()Integer") MethodHandle mh03 = MethodHandles.constant(Integer.class, null);
    @Signature("()Void") MethodHandle mh04 = MethodHandles.constant(Void.class, null);

    // :: error: (methodhandles.constant.incompatible)
    MethodHandle mh11 = MethodHandles.constant(String.class, 1);
    // :: error: (methodhandles.constant.incompatible)
    MethodHandle mh12 = MethodHandles.constant(int.class, 1L);
    // :: error: (methodhandles.constant.incompatible)
    MethodHandle mh13 = MethodHandles.constant(int.class, null);
    // :: error: (methodhandles.constant.incompatible)
    MethodHandle mh14 = MethodHandles.constant(void.class, null);
    // :: error: (methodhandles.constant.incompatible)
    MethodHandle mh15 = MethodHandles.constant(String.class, new Object());

    // :: error: (methodhandles.constant.incompatible)
    MethodHandles.constant(cUnknown, new Object());
  }
}