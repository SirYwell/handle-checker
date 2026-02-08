import org.checkerframework.checker.handles.qual.Signature;

import java.io.IOException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

class ThrowExceptionTest {
  void testThrowExceptionSimple(
      Class<? extends Throwable> cUnknown
  ) {
    @Signature("(Exception)int") MethodHandle mh00 = MethodHandles.throwException(int.class, Exception.class);
    @Signature("(IOException)Object") MethodHandle mh01 = MethodHandles.throwException(Object.class, IOException.class);
    @Signature("(Throwable)void") MethodHandle mh02 = MethodHandles.throwException(void.class, Throwable.class);

    MethodHandles.throwException(void.class, cUnknown);
    MethodHandles.throwException(cUnknown, Exception.class);
  }
}