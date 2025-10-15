import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import org.checkerframework.checker.handles.qual.Signature;

class FindConstructorTest {
  void testSimple(
      Class<?> clazz
  ) throws NoSuchMethodException, IllegalAccessException {
    final MethodHandles.Lookup lookup = MethodHandles.lookup();
    @Signature("(String)String") MethodHandle mh00 = lookup.findConstructor(String.class, MethodType.methodType(void.class, String.class));
    @Signature("(char[])String") MethodHandle mh01 = lookup.findConstructor(String.class, MethodType.methodType(void.class, char[].class));

    // :: error: (methodhandles.findctor.return.type.void)
    MethodHandle mh10 = lookup.findConstructor(clazz, MethodType.methodType(int.class, char[].class));
    // :: error: (methodhandles.findctor.return.type.void)
    MethodHandle mh11 = lookup.findConstructor("".getClass(), MethodType.methodType(int.class, char[].class));
  }
}
