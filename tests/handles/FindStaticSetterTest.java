import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

import org.checkerframework.checker.handles.qual.Signature;

class FindStaticSetterTest {
  void testSimple(
  ) throws Throwable {
    final MethodHandles.Lookup lookup = MethodHandles.lookup();
    @Signature("(int)void") MethodHandle mh00 = lookup.findStaticSetter(StaticSetters.class, "intField", int.class);
    @Signature("(StaticSetters)void") MethodHandle mh01 = lookup.findStaticSetter(StaticSetters.class, "gettersField", StaticSetters.class);

    // :: error: (methodhandles.findstaticsetter.void)
    MethodHandle mh10 = lookup.findStaticSetter(void.class, "containerField", StaticSetters.class);
    // :: error: (methodhandles.findstaticsetter.void)
    MethodHandle mh11 = lookup.findStaticSetter(StaticSetters.class, "gettersField", void.class);
  }

}
class StaticSetters {
  static int intField;
  static Getters gettersField;
}
