import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

class FindStaticGetterTest {
  void testSimple(
  ) throws Throwable {
    final MethodHandles.Lookup lookup = MethodHandles.lookup();
    @Signature("()int") MethodHandle mh00 = lookup.findStaticGetter(StaticGetters.class, "intField", int.class);
    @Signature("()StaticGetters") MethodHandle mh01 = lookup.findStaticGetter(StaticGetters.class, "gettersField", StaticGetters.class);

    // :: error: (methodhandles.findfield.owner.reference)
    MethodHandle mh10 = lookup.findStaticGetter(void.class, "containerField", StaticGetters.class);
    // :: error: (methodhandles.findfield.field.void)
    MethodHandle mh11 = lookup.findStaticGetter(StaticGetters.class, "gettersField", void.class);
  }

}
class StaticGetters {
  static int intField;
  static StaticGetters gettersField;
}
