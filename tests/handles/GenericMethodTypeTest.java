import org.checkerframework.checker.handles.qual.*;

import java.lang.invoke.*;

class GenericMethodTypeTest {
  void testGenericMethodTypeSimple(
      int iUnknown,
      boolean bUnknown
  ) {
    @Signature("(Object)Object") MethodType mt01 = MethodType.genericMethodType(1);
    @Signature("(Object,Object)Object") MethodType mt02 = MethodType.genericMethodType(2);
    @Signature("()Object") MethodType mt03 = MethodType.genericMethodType(0);

    @Signature("(Object,Object[])Object") MethodType mt11 = MethodType.genericMethodType(1, true);
    @Signature("(Object,Object,Object)Object") MethodType mt12 = MethodType.genericMethodType(3, false);

    // :: error: (methodtype.parameter.count)
    MethodType mt21 = MethodType.genericMethodType(255, true);
    MethodType mt22 = MethodType.genericMethodType(254, true);
    // :: error: (methodtype.parameter.count)
    MethodType mt23 = MethodType.genericMethodType(-1);
    // :: error: (methodtype.parameter.count)
    MethodType mt31 = MethodType.genericMethodType(256, false);
    MethodType mt32 = MethodType.genericMethodType(255, false);
    MethodType mt33 = MethodType.genericMethodType(255);

    // :: error: (unknown.input)
    MethodType.genericMethodType(iUnknown);
    // :: error: (unknown.input)
    MethodType.genericMethodType(0, bUnknown);
  }
}