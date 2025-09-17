import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;

// Test subtyping relationships for the Handle Checker.
class SubtypeTest {
  @Signature("(int)int") MethodHandle field;
  SubtypeTest() {
    field = MethodHandles.identity(int.class);
  }
  void allSubtypingRelationships() {
    MethodHandle mh = MethodHandles.identity(int.class);
    field = mh;
  }
}
