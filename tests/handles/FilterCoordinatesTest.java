import org.checkerframework.checker.handles.qual.Accessor;
import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

class FilterCoordinatesTest {
    void testFilterCoordinatesSimple(
        @Accessor("(;String)") VarHandle vh00,
        @Accessor("(int;int)") VarHandle vh01,
        @Signature("(int)int") MethodHandle mh01,
        @Accessor("(float,int,double;float)") VarHandle vh02,
        @Signature("(float,int,double)float") MethodHandle mh02,
        @Signature("(float)int") MethodHandle mh03,
        @Signature("(float)void") MethodHandle mh04,
        MethodHandle mhUnknown,
        VarHandle vhUnknown,
        int iUnknown
    ) throws Throwable {
        @Accessor("(;String)") VarHandle mh10 = MethodHandles.filterCoordinates(vh00, 0);
        @Accessor("(int;int)") VarHandle mh11 = MethodHandles.filterCoordinates(vh01, 0, mh01);
        @Accessor("(float;int)") VarHandle mh12 = MethodHandles.filterCoordinates(vh01, 0, mh03);

        // :: error: (methodhandles.filterarguments.pos.range)
        VarHandle mh20 = MethodHandles.filterCoordinates(vh00, 0, mh01);
        // :: error: (methodhandles.filter.parameter.count)
        VarHandle mh30 = MethodHandles.filterCoordinates(vh01, 0, mh02);
        // :: error: (methodhandles.filter.return.void)
        VarHandle mh40 = MethodHandles.filterCoordinates(vh01, 0, mh04);
        // :: error: (methodhandles.filterarguments.type.mismatch)
        VarHandle mh50 = MethodHandles.filterCoordinates(vh02, 0, mh01);
        // TODO allow null error: (methodhandles.filter.null)
        VarHandle mh52 = MethodHandles.filterCoordinates(vh02, 1, mh01, null);
        // TODO allow null error: (methodhandles.filter.null)
        VarHandle mh53 = MethodHandles.filterCoordinates(vh02, 1, null, mh01);

        // :: error: (methodhandles.filterarguments.type.mismatch)
        MethodHandles.filterCoordinates(vhUnknown, 0);
        // :: error: (methodhandles.filterarguments.type.mismatch)
        MethodHandles.filterCoordinates(vh00, iUnknown);
        // :: error: (methodhandles.filterarguments.type.mismatch)
        MethodHandles.filterCoordinates(vh00, 0, mhUnknown);
    }
}
