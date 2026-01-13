package combined;

import org.checkerframework.checker.handles.qual.Accessor;
import org.checkerframework.checker.handles.qual.Layout;
import org.checkerframework.checker.handles.qual.Signature;

class AssignmentTest {

    void testSignature(
        @Signature({"(int)long", "(long)int"}) Object o
    ) {
        @Signature({"(long)int", "(int)long"}) Object x = o;
    }

    void testAccessor(
        @Accessor({"(int;long)", "(long;int)"}) Object o
    ) {
        @Accessor({"(long;int)", "(int;long)"}) Object x = o;
    }

    void testLayout(
        @Layout({"i", "l"}) Object o
    ) {
        @Layout({"l", "i"}) Object x = o;
    }
}
