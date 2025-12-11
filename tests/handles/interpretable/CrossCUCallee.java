package interpretable;

import org.checkerframework.checker.handles.qual.Interpretable;

import java.lang.invoke.MethodType;

public class CrossCUCallee {

    @Interpretable
    static MethodType prepare(MethodType other) {
        return other.unwrap().changeReturnType(double.class);
    }
}
