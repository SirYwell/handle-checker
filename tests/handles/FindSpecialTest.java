import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.AbstractCollection;
import java.util.AbstractList;

import org.checkerframework.checker.handles.qual.Signature;

class FindSpecialTest {
  void testSimple(
  ) throws NoSuchMethodException, IllegalAccessException {
    final MethodHandles.Lookup lookup = MethodHandles.lookup();
    @Signature("(AbstractList)boolean") MethodHandle mh00 = lookup.findSpecial(AbstractCollection.class, "isEmpty", MethodType.methodType(boolean.class), AbstractList.class);
  }
}