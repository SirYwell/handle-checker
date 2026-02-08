import org.checkerframework.checker.handles.qual.Accessor;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

class DropCoordinatesTest {
    void testDropCoordinatesSimple(
        @Accessor("(;String)") VarHandle vh00,
        @Accessor("(int;int)") VarHandle vh01,
        @Accessor("(float,int,double;float)") VarHandle vh02,
        VarHandle vhUnknown,
        Class<?> cUnknown,
        int iUnknown
    ) throws Throwable {
        @Accessor("(;String)") VarHandle vh10 = MethodHandles.dropCoordinates(vh00, 0);
        @Accessor("(int;String)") VarHandle vh11 = MethodHandles.dropCoordinates(vh00, 0, int.class);
        @Accessor("(int,double;String)") VarHandle vh12 = MethodHandles.dropCoordinates(vh00, 0, int.class, double.class);

        @Accessor("(double,int;int)") VarHandle vh20 = MethodHandles.dropCoordinates(vh01, 0, double.class);
        @Accessor("(int,double;int)") VarHandle vh21 = MethodHandles.dropCoordinates(vh01, 1, double.class);

        @Accessor("(char,float,int,double;float)") VarHandle vh30 = MethodHandles.dropCoordinates(vh02, 0, char.class);
        @Accessor("(float,char,int,double;float)") VarHandle vh31 = MethodHandles.dropCoordinates(vh02, 1, char.class);
        @Accessor("(float,int,char,double;float)") VarHandle vh32 = MethodHandles.dropCoordinates(vh02, 2, char.class);
        @Accessor("(float,int,double,char;float)") VarHandle vh33 = MethodHandles.dropCoordinates(vh02, 3, char.class);
        @Accessor("(float,char,String,int,double;float)") VarHandle vh34 = MethodHandles.dropCoordinates(vh02, 1, char.class, String.class);

        // :: error: (methodtype.parameter.index)
        VarHandle vh40 = MethodHandles.dropCoordinates(vh00, 1);
        // :: error: (methodtype.parameter.index)
        VarHandle vh41 = MethodHandles.dropCoordinates(vh02, -1);
        // :: error: (methodtype.parameter.index)
        VarHandle vh42 = MethodHandles.dropCoordinates(vh02, 4);
        // :: error: (disallowed.void)
        VarHandle vh43 = MethodHandles.dropCoordinates(vh00, 0, void.class);

        // :: error: (methodtype.parameter.index.outofbounds)
        MethodHandles.dropCoordinates(vhUnknown, 0, int.class);
        // :: error: (methodtype.parameter.index.outofbounds)
        MethodHandles.dropCoordinates(vh00, iUnknown, int.class);
        // :: error: (disallowed.void)
        MethodHandles.dropCoordinates(vh00, 0, cUnknown);
    }
}
