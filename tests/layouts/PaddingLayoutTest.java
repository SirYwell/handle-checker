import org.checkerframework.checker.handles.qual.Layout;

import java.lang.foreign.MemoryLayout;
import java.lang.foreign.PaddingLayout;

class PaddingLayoutTest {

    void test(
        int iUnknown
    ) {
        @Layout("<123>") PaddingLayout pl00 = MemoryLayout.paddingLayout(123);

        // :: error: (layout.padding.nonpositive.size)
        PaddingLayout pl10 = MemoryLayout.paddingLayout(0);
        // :: error: (layout.padding.nonpositive.size)
        PaddingLayout pl11 = MemoryLayout.paddingLayout(-1);

        // :: error: (layout.padding.nonpositive.size)
        MemoryLayout.paddingLayout(iUnknown);
    }
}
