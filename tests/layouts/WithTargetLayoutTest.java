import org.checkerframework.checker.handles.qual.Layout;

import java.lang.foreign.AddressLayout;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;

class WithTargetLayoutTest {

    void test(
        @Layout("a(n)") AddressLayout al00,
        @Layout("a%2(m)") AddressLayout al01,
        AddressLayout alUnknown,
        MemoryLayout mlUnknown
    ) {
        @Layout("a(n):i") AddressLayout al10 = al00.withTargetLayout(ValueLayout.JAVA_INT);
        @Layout("a%2(m):{}") AddressLayout al11 = al01.withTargetLayout(MemoryLayout.structLayout());
        @Layout("a%2(m):|{}(t)") AddressLayout al12 = al11.withTargetLayout(MemoryLayout.unionLayout().withName("t"));
        @Layout("a%2(_):|{}(t)") AddressLayout al13 = al12.withName("_");

        alUnknown.withTargetLayout(ValueLayout.JAVA_INT);
        al00.withTargetLayout(mlUnknown);
    }
}
