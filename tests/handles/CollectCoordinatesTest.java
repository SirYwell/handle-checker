import org.checkerframework.checker.handles.qual.Accessor;
import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

class CollectCoordinatesTest {
    void testCollectCoordinatesSimple(
        @Accessor("(;char)") VarHandle vh00,
        @Accessor("(int;char)") VarHandle vh01,
        @Accessor("(;int)") VarHandle vh02,
        @Signature("()void") MethodHandle mh00,
        @Signature("(int)void") MethodHandle mh01,
        @Signature("()long") MethodHandle mh02,
        MethodHandle mhUnknown,
        VarHandle vhUnknown,
        int iUnknown
    ) throws Throwable {
        @Accessor("(;char)") VarHandle vh10 = MethodHandles.collectCoordinates(vh00, 0, mh00);
        @Accessor("(int;char)") VarHandle vh11 = MethodHandles.collectCoordinates(vh00, 0, mh01);
        @Accessor("(int;char)") VarHandle vh12 = MethodHandles.collectCoordinates(vh01, 0, mh00);
        @Accessor("(int,int;char)") VarHandle vh13 = MethodHandles.collectCoordinates(vh01, 0, mh01);
        @Accessor("(int,int;char)") VarHandle vh14 = MethodHandles.collectCoordinates(vh01, 1, mh01);

        // :: error: (methodhandles.collectcoordinates.pos)
        VarHandle vh20 = MethodHandles.collectCoordinates(vh00, 1, mh00);
        // :: error: (methodhandles.collectcoordinates.pos)
        VarHandle vh21 = MethodHandles.collectCoordinates(vh00, -1, mh00);
        // :: error: (methodhandles.collectcoordinates.pos)
        VarHandle vh23 = MethodHandles.collectCoordinates(vh01, 2, mh00);
        // :: error: (methodhandles.collectcoordinates.type.mismatch)
        VarHandle vh24 = MethodHandles.collectCoordinates(vh01, 0, mh02);

        // :: error: (methodhandles.collectcoordinates.type.mismatch)
        MethodHandles.collectCoordinates(vhUnknown, 0, mh00);
        // :: error: (methodhandles.collectcoordinates.type.mismatch)
        MethodHandles.collectCoordinates(vh00, 0, mhUnknown);
        // :: error: (methodhandles.collectcoordinates.type.mismatch)
        MethodHandles.collectCoordinates(vh00, iUnknown, mh00);
    }
}
