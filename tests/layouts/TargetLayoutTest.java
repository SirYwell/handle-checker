import org.checkerframework.checker.handles.qual.Layout;

import java.lang.foreign.AddressLayout;
import java.lang.foreign.MemoryLayout;
import java.util.Optional;

class TargetLayoutTest {

    void test(
        @Layout("a(n):i") AddressLayout al00,
        @Layout("a%2(_):|{}(t)") AddressLayout al01,
        AddressLayout alUnknown
    ) {
        Optional<@Layout("i") MemoryLayout> oml10 = al00.targetLayout();
        @Layout("i") MemoryLayout ml10 = al00.targetLayout().orElseThrow();
        @Layout("|{}(t)") MemoryLayout ml11 = al01.targetLayout().orElseThrow();

        Optional<MemoryLayout> oml11 = alUnknown.targetLayout();
    }
}
