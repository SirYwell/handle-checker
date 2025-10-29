import org.checkerframework.checker.handles.qual.Accessor;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

class FindVarHandleTest {
  void testSimple(
  ) throws Throwable {
    final MethodHandles.Lookup lookup = MethodHandles.lookup();
    @Accessor("(VarHandles;int)") VarHandle mh00 = lookup.findVarHandle(VarHandles.class, "intField", int.class);
    @Accessor("(VarHandles;VarHandles)") VarHandle mh01 = lookup.findVarHandle(VarHandles.class, "varHandlesField", VarHandles.class);

    // :: error: (methodhandles.findvarhandle.receiver.not.declared)
    VarHandle mh10 = lookup.findVarHandle(void.class, "containerField", VarHandles.class);
    // :: error: (methodhandles.findvarhandle.field.void)
    VarHandle mh11 = lookup.findVarHandle(VarHandles.class, "varHandlesField", void.class);
  }

}
class VarHandles {
  int intField;
  VarHandles varHandlesField;
}
