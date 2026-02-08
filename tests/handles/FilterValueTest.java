import org.checkerframework.checker.handles.qual.Accessor;
import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

class FilterValueTest {
    void testFilterValueSimple(
        @Accessor("(;int)") VarHandle vh00,
        @Accessor("(byte[];int)") VarHandle vh01,
        @Signature("(int)float") MethodHandle mh00,
        @Signature("(float)int") MethodHandle mh01,
        @Signature("(String,int)float") MethodHandle mh02,
        @Signature("(String,float)int") MethodHandle mh03,
        @Signature("(char,float)int") MethodHandle mh04,
        MethodHandle mhUnknown,
        VarHandle vhUnknown
    ) throws Throwable {
        @Accessor("(;float)") VarHandle vh10 = MethodHandles.filterValue(vh00, mh01, mh00);
        @Accessor("(byte[];float)") VarHandle vh11 = MethodHandles.filterValue(vh01, mh01, mh00);
        @Accessor("(String;float)") VarHandle vh12 = MethodHandles.filterValue(vh00, mh03, mh02);
        @Accessor("(byte[],String;float)") VarHandle vh13 = MethodHandles.filterValue(vh01, mh03, mh02);

        // :: error: (methodhandles.filtervalue.parameter.count.mismatch)
        VarHandle vh20 = MethodHandles.filterValue(vh00, mh03, mh00);
        // :: error: (methodhandles.filtervalue.variable.type.mismatch)
        VarHandle vh21 = MethodHandles.filterValue(vh00, mh02, mh00);
        // :: error: (methodhandles.filtervalue.variable.type.mismatch)
        VarHandle vh22 = MethodHandles.filterValue(vh00, mh01, mh01);
        // :: error: (methodhandles.filtervalue.variable.type.mismatch)
        VarHandle vh23 = MethodHandles.filterValue(vh00, mh00, mh01);
        // :: error: (methodhandles.filtervalue.parameter.type.mismatch)
        VarHandle vh24 = MethodHandles.filterValue(vh00, mh04, mh02);

        // :: error: (methodhandles.filtervalue.variable.type.mismatch)
        MethodHandles.filterValue(vhUnknown, mh01, mh00);
        // :: error: (methodhandles.filtervalue.variable.type.mismatch)
        MethodHandles.filterValue(vh00, mhUnknown, mh00);
        // :: error: (methodhandles.filtervalue.variable.type.mismatch)
        MethodHandles.filterValue(vh00, mh01, mhUnknown);
    }
}
