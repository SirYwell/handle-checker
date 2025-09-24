import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;

class ArrayConstructorTest {
  void testArrayConstructorSimple() {
    @Signature("(int)int[]") MethodHandle mh00 = MethodHandles.arrayConstructor(int[].class);
    @Signature("(int)String[][]") MethodHandle mh01 = MethodHandles.arrayConstructor(String[][].class);


    // :: error: (methodhandles.arraytype)
    MethodHandle mh11 = MethodHandles.arrayConstructor(String.class);
    // :: error: (methodhandles.arraytype)
    MethodHandle mh12 = MethodHandles.arrayConstructor(int.class);
  }
}