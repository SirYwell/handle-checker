import org.checkerframework.checker.handles.qual.Accessor;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.List;

class FindStaticVarHandleTest {
  void testSimple(
  ) throws Throwable {
    final MethodHandles.Lookup lookup = MethodHandles.lookup();
    @Accessor("(;int)") VarHandle mh00 = lookup.findStaticVarHandle(StaticVarHandles.class, "intField", int.class);
    @Accessor("(;StaticVarHandles)") VarHandle mh01 = lookup.findStaticVarHandle(StaticVarHandles.class, "varHandlesField", StaticVarHandles.class);
    @Accessor("(;List)") VarHandle mh02 = lookup.findStaticVarHandle(StaticVarHandles.class, "listField", List.class);

    // :: error: (methodhandles.findstaticvarhandle.receiver.not.declared)
    VarHandle mh10 = lookup.findStaticVarHandle(void.class, "containerField", StaticVarHandles.class);
    // :: error: (methodhandles.findstaticvarhandle.field.void)
    VarHandle mh11 = lookup.findStaticVarHandle(StaticVarHandles.class, "varHandlesField", void.class);
  }

}
class StaticVarHandles<T> {
  static int intField;
  static StaticVarHandles<Float> varHandlesField;
  static List<String> listField;
}
