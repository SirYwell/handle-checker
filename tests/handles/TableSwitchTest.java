import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

class TableSwitchTest {
    void testTableSwitchSimple(
        @Signature("(int)void") MethodHandle mh00,
        @Signature("(int,double)boolean") MethodHandle mh01,
        @Signature("(float)int") MethodHandle mh02,
        @Signature("(float)void") MethodHandle mh03,
        @Signature("(int,short)boolean") MethodHandle mh04,
        MethodHandle mhUnknown
    ) throws Throwable {
        @Signature("(int)void") MethodHandle mh10 = MethodHandles.tableSwitch(mh00, mh00);
        @Signature("(int)void") MethodHandle mh11 = MethodHandles.tableSwitch(mh00, mh00, mh00, mh00);
        @Signature("(int,double)boolean") MethodHandle mh12 = MethodHandles.tableSwitch(mh01, mh01, mh01);

        // :: error: (methodhandles.tableswitch.parameters.mismatch)
        MethodHandle mh20 = MethodHandles.tableSwitch(mh00, mh03);
        // :: error: (methodhandles.tableswitch.no.targets)
        MethodHandle mh21 = MethodHandles.tableSwitch(mh00);
        // :: error: (methodhandles.tableswitch.leading.int.parameter)
        MethodHandle mh22 = MethodHandles.tableSwitch(mh02, mh02);
        // :: error: (methodhandles.tableswitch.parameters.mismatch)
        MethodHandle mh23 = MethodHandles.tableSwitch(mh01, mh04);
        // :: error: (methodhandles.tableswitch.parameters.mismatch)
        MethodHandle mh24 = MethodHandles.tableSwitch(mh01, mh01, mh04);

        // :: error: (methodhandles.tableswitch.leading.int.parameter)
        MethodHandles.tableSwitch(mhUnknown, mh00);
        // :: error: (methodhandles.tableswitch.leading.int.parameter)
        MethodHandles.tableSwitch(mh00, mhUnknown);
    }
}
