import org.checkerframework.checker.handles.qual.Layout;

import java.lang.foreign.MemoryLayout;

class SelectTest {

    void test(
        @Layout("i(a)") MemoryLayout ml00,
        @Layout("{i(b)}") MemoryLayout ml01,
        @Layout("|{i(c)}") MemoryLayout ml02,
        @Layout("{i(d),s(e)}") MemoryLayout ml03,
        @Layout("|{i(f),f(g)}") MemoryLayout ml04,
        @Layout("[10;i(h)]") MemoryLayout ml05,
        @Layout("[10;{i,{b(i)}}]") MemoryLayout ml06,
        MemoryLayout mlUnknown,
        MemoryLayout.PathElement peUnknown
    ) {
        @Layout("i(a)") MemoryLayout ml10 = ml00.select();

        @Layout("i(b)") MemoryLayout ml20 = ml01.select(MemoryLayout.PathElement.groupElement(0));
        @Layout("i(b)") MemoryLayout ml21 = ml01.select(MemoryLayout.PathElement.groupElement("b"));

        @Layout("i(c)") MemoryLayout ml30 = ml02.select(MemoryLayout.PathElement.groupElement(0));
        @Layout("i(c)") MemoryLayout ml31 = ml02.select(MemoryLayout.PathElement.groupElement("c"));

        @Layout("i(d)") MemoryLayout ml40 = ml03.select(MemoryLayout.PathElement.groupElement(0));
        @Layout("i(d)") MemoryLayout ml41 = ml03.select(MemoryLayout.PathElement.groupElement("d"));
        @Layout("s(e)") MemoryLayout ml42 = ml03.select(MemoryLayout.PathElement.groupElement(1));
        @Layout("s(e)") MemoryLayout ml43 = ml03.select(MemoryLayout.PathElement.groupElement("e"));

        @Layout("i(f)") MemoryLayout ml50 = ml04.select(MemoryLayout.PathElement.groupElement(0));
        @Layout("i(f)") MemoryLayout ml51 = ml04.select(MemoryLayout.PathElement.groupElement("f"));
        @Layout("f(g)") MemoryLayout ml52 = ml04.select(MemoryLayout.PathElement.groupElement(1));
        @Layout("f(g)") MemoryLayout ml53 = ml04.select(MemoryLayout.PathElement.groupElement("g"));


        @Layout("i(h)") MemoryLayout ml60 = ml05.select(MemoryLayout.PathElement.sequenceElement());

        @Layout("b(i)") MemoryLayout ml70 = ml06.select(
            MemoryLayout.PathElement.sequenceElement(),
            MemoryLayout.PathElement.groupElement(1),
            MemoryLayout.PathElement.groupElement("i")
        );

        // :: error: (layout.path.selecting.sequence.index)
        MemoryLayout ml80 = ml05.select(MemoryLayout.PathElement.sequenceElement(0));
        // :: error: (layout.path.selecting.sequence.index)
        MemoryLayout ml81 = ml05.select(MemoryLayout.PathElement.sequenceElement(0, 2));
        // :: error: (layout.path.mismatch.open.sequence)
        MemoryLayout ml82 = ml00.select(MemoryLayout.PathElement.sequenceElement());
        // :: error: (layout.path.mismatch.name.group)
        MemoryLayout ml83 = ml00.select(MemoryLayout.PathElement.groupElement("a"));
        // :: error: (layout.path.mismatch.name.group.missing)
        MemoryLayout ml84 = ml01.select(MemoryLayout.PathElement.groupElement("a"));
        // :: error: (layout.path.mismatch.index.group)
        MemoryLayout ml85 = ml00.select(MemoryLayout.PathElement.groupElement(0));
        // :: error: (layout.path.mismatch.index.group.out.of.bounds)
        MemoryLayout ml86 = ml03.select(MemoryLayout.PathElement.groupElement(2));

        // :: error: (layout.path.selecting.unknown)
        mlUnknown.select(MemoryLayout.PathElement.groupElement(0));
        // :: error: (layout.path.selecting.unknown)
        ml01.select(peUnknown);
    }
}
