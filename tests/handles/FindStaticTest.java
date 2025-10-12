import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import org.checkerframework.checker.handles.qual.Signature;

class FindStaticTest {
  void testSimple(
  ) throws NoSuchMethodException, IllegalAccessException {
    final MethodHandles.Lookup lookup = MethodHandles.lookup();
    @Signature("(int)String") MethodHandle mh00 = lookup.findStatic(String.class, "valueOf", MethodType.methodType(String.class, int.class));
    // @Signature("(int...)int") MethodHandle mh01 = lookup.findStatic(FindStaticTest.class, "sum", MethodType.methodType(int.class, int[].class));
  }

  static int sum(int... all) {
    int sum = 0;
    for (int i : all) {
      sum += i;
    }
    return sum;
  }
}