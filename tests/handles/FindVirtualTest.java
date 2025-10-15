import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import org.checkerframework.checker.handles.qual.Signature;

class FindVirtualTest {
  void testSimple(
  ) throws NoSuchMethodException, IllegalAccessException {
    final MethodHandles.Lookup lookup = MethodHandles.lookup();
    @Signature("(String)int") MethodHandle mh00 = lookup.findVirtual(String.class, "length", MethodType.methodType(int.class));
    @Signature("(String,int)char") MethodHandle mh01 = lookup.findVirtual(String.class, "charAt", MethodType.methodType(char.class, int.class));
  }
}