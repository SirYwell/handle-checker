import org.checkerframework.checker.handles.qual.PathElement;

import java.lang.foreign.MemoryLayout;

class PathElementTest {
    void test(
        long lUnknown,
        String sUnknown
    ) {
        MemoryLayout.@PathElement("*") PathElement pe00 = MemoryLayout.PathElement.dereferenceElement();

        MemoryLayout.@PathElement("[]") PathElement pe10 = MemoryLayout.PathElement.sequenceElement();
        MemoryLayout.@PathElement("[1]") PathElement pe11 = MemoryLayout.PathElement.sequenceElement(1);
        // :: error: (pathelement.sequence.byindex.outofbounds)
        MemoryLayout.PathElement pe12 = MemoryLayout.PathElement.sequenceElement(-2);
        MemoryLayout.@PathElement("[2:3]") PathElement pe13 = MemoryLayout.PathElement.sequenceElement(2, 3);
        MemoryLayout.@PathElement("[2:-3]") PathElement pe14 = MemoryLayout.PathElement.sequenceElement(2, -3);
        // :: error: (pathelement.sequence.byrange.zerostep)
        MemoryLayout.PathElement pe15 = MemoryLayout.PathElement.sequenceElement(2, 0);
        // :: error: (pathelement.sequence.byrange.outofbounds)
        MemoryLayout.PathElement pe16 = MemoryLayout.PathElement.sequenceElement(-1, 1);

        MemoryLayout.@PathElement("{#0}") PathElement pe20 = MemoryLayout.PathElement.groupElement(0);
        MemoryLayout.@PathElement("{#10}") PathElement pe21 = MemoryLayout.PathElement.groupElement(10);
        MemoryLayout.@PathElement("{a}") PathElement pe22 = MemoryLayout.PathElement.groupElement("a");
        MemoryLayout.@PathElement("{xyz}") PathElement pe23 = MemoryLayout.PathElement.groupElement("xyz");
        // :: error: (layout.group.index.negative)
        MemoryLayout.PathElement pe24 = MemoryLayout.PathElement.groupElement(-1);

        // :: error: (layout.group.index.negative)
        MemoryLayout.PathElement.groupElement(lUnknown);
        // :: error: (pathelement.sequence.byindex.outofbounds)
        MemoryLayout.PathElement.sequenceElement(lUnknown);
        // :: error: (pathelement.sequence.byrange.outofbounds)
        MemoryLayout.PathElement.sequenceElement(lUnknown, 1);
        // :: error: (pathelement.sequence.byrange.zerostep)
        MemoryLayout.PathElement.sequenceElement(0, lUnknown);


        MemoryLayout.PathElement.groupElement(sUnknown);
    }
}