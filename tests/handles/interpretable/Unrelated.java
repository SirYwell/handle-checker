package interpretable;

import org.checkerframework.checker.handles.qual.Interpretable;

public class Unrelated {
    // :: warning: (interpretable.unrelated)
    static final String s = s();

    @Interpretable
    static String s() {
        return "";
    }
}
