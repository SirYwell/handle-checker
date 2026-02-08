import de.sirywell.handlechecker.qual.Descriptor;
import de.sirywell.handlechecker.qual.Layout;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemoryLayout;
import java.util.Optional;

class ReturnLayoutTest {

    void test(
        @Descriptor("()i") FunctionDescriptor fd00,
        FunctionDescriptor fdUnknown
    ) {
        Optional<@Layout("i") MemoryLayout> orl = fd00.returnLayout();
        @Layout("i") MemoryLayout ml00 = orl.orElseThrow();

        Optional<MemoryLayout> orl2 = fdUnknown.returnLayout();
    }
}
