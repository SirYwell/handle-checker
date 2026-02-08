import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

import static java.lang.invoke.MethodHandles.identity;

class IdentityTest {
  void testSimple(
      Class<?> cUnknown
  ) {
    @Signature("(int)int") MethodHandle mh00 = MethodHandles.identity(int.class);
    @Signature("(Object)Object") MethodHandle mh01 = MethodHandles.identity(Object.class);
    @Signature("(char[])char[]") MethodHandle mh02 = MethodHandles.identity(char[].class);
    @Signature("(char[])char[]") MethodHandle mh03 = identity(char[].class);

    // :: error: (methodhandles.identity.void)
    MethodHandle mh11 = MethodHandles.identity(void.class);

    // :: error: (methodhandles.identity.void)
    MethodHandles.identity(cUnknown);
  }
}