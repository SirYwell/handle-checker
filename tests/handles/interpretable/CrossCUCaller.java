package interpretable;

import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodType;

public class CrossCUCaller {
    void m() {
        @Signature("(float,String,short)double") MethodType mt00
            = CrossCUCallee.prepare(MethodType.methodType(int.class, float.class, String.class, Short.class));
    }
}
