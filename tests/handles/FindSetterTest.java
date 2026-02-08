import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

class FindSetterTest {
  void testSimple(
  ) throws Throwable {
    final MethodHandles.Lookup lookup = MethodHandles.lookup();
    @Signature("(Setters,int)void") MethodHandle mh00 = lookup.findSetter(Setters.class, "intField", int.class);
    @Signature("(Setters,Setters)void") MethodHandle mh01 = lookup.findSetter(Setters.class, "settersField", Setters.class);

    // :: error: (methodhandles.findfield.owner.reference)
    MethodHandle mh10 = lookup.findSetter(void.class, "containerField", Setters.class);
    // :: error: (methodhandles.findfield.field.void)
    MethodHandle mh11 = lookup.findSetter(Setters.class, "settersField", void.class);
  }

}
class Setters {
  int intField;
  Setters settersField;
}
