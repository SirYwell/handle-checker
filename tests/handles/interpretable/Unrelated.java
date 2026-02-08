package interpretable;

import de.sirywell.handlechecker.qual.Interpretable;

public class Unrelated {
    // :: warning: (interpretable.unrelated)
    static final String s = s();

    @Interpretable
    static String s() {
        return "";
    }
}
