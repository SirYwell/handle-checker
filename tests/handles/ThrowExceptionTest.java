import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;
import java.io.IOException;

class ThrowExceptionTest {
  void testThrowExceptionSimple(
      Class<? extends Throwable> cUnknown
  ) {
    @Signature("(Exception)int") MethodHandle mh00 = MethodHandles.throwException(int.class, Exception.class);
    @Signature("(IOException)Object") MethodHandle mh01 = MethodHandles.throwException(Object.class, IOException.class);
    @Signature("(Throwable)void") MethodHandle mh02 = MethodHandles.throwException(void.class, Throwable.class);

    // :: error: (unknown.input)
    MethodHandles.throwException(void.class, cUnknown);
    // :: error: (unknown.input)
    MethodHandles.throwException(cUnknown, Exception.class);
  }
}