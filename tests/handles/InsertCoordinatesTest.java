import org.checkerframework.checker.handles.qual.Accessor;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

class InsertCoordinatesTest {
  void testInsertCoordinatesSimple(
      @Accessor("(;int)") VarHandle vh00,
      @Accessor("(int;int)") VarHandle vh01,
      @Accessor("(int,float,String,CharSequence;int)") VarHandle vh02,
      VarHandle vhUnknown,
      int iUnknown
  ) {
    @Accessor("(;int)") VarHandle vh10 = MethodHandles.insertCoordinates(vh00, 0);
    @Accessor("(;int)") VarHandle vh11 = MethodHandles.insertCoordinates(vh01, 0, 123);
    @Accessor("(int,String,CharSequence;int)") VarHandle vh12 = MethodHandles.insertCoordinates(vh02, 1, 123);
    @Accessor("(int,float;int)") VarHandle vh13 = MethodHandles.insertCoordinates(vh02, 2, "a", "b");

    // :: error: (methodhandles.insert.pos.range)
    VarHandle vh20 = MethodHandles.insertCoordinates(vh00, -1);
    // :: error: (methodhandles.insert.pos.range)
    VarHandle vh21 = MethodHandles.insertCoordinates(vh00, 0, 321);
    // :: error: (methodhandles.insert.type.mismatch)
    VarHandle vh22 = MethodHandles.insertCoordinates(vh01, 0, 321f);

    // :: error: (methodhandles.insert.pos.range)
    MethodHandles.insertCoordinates(vhUnknown, 0, 321d);
    // :: error: (methodhandles.insert.pos.range)
    MethodHandles.insertCoordinates(vh01, iUnknown, 42);
  }
}