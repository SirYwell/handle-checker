import org.checkerframework.checker.handles.qual.Layout;

import java.lang.foreign.AddressLayout;

class WithoutTargetLayoutTest {

    void test(
        @Layout("a(n):i") AddressLayout al00,
        @Layout("a%2(_):|{}(t)") AddressLayout al01,
        AddressLayout alUnknown
    ) {
        @Layout("a(n)") AddressLayout al10 = al00.withoutTargetLayout();
        @Layout("a%2(_)") AddressLayout al11 = al01.withoutTargetLayout();
        @Layout("a%2(_)") AddressLayout al12 = al01.withoutTargetLayout()
            .withoutTargetLayout()
            .withoutTargetLayout();

        alUnknown.withoutTargetLayout();
    }
}
