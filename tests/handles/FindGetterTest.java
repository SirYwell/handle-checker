import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

import org.checkerframework.checker.handles.qual.Signature;

class FindGetterTest {
  void testSimple(
  ) throws Throwable {
    final MethodHandles.Lookup lookup = MethodHandles.lookup();
    @Signature("(Getters)int") MethodHandle mh00 = lookup.findGetter(Getters.class, "intField", int.class);
    @Signature("(Getters)Getters") MethodHandle mh01 = lookup.findGetter(Getters.class, "gettersField", Getters.class);

    // :: error: (methodhandles.findgetter.void)
    MethodHandle mh10 = lookup.findGetter(void.class, "containerField", Getters.class);
    // :: error: (methodhandles.findgetter.void)
    MethodHandle mh11 = lookup.findGetter(Getters.class, "gettersField", void.class);
  }

}
class Getters {
  int intField;
  Getters gettersField;
}
