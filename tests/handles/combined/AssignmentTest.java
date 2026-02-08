package combined;

import de.sirywell.handlechecker.qual.Accessor;
import de.sirywell.handlechecker.qual.Layout;
import de.sirywell.handlechecker.qual.Signature;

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
