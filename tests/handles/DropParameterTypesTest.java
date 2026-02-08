import org.checkerframework.checker.handles.qual.Signature;

import java.lang.invoke.MethodType;

class DropParameterTypesTest {
  void testDropParameterTypesSimple(
      @Signature("(int)void") MethodType mt00,
      @Signature("(int,double,float,char,byte,long)void") MethodType mt10,
      int iUnknown
  ) {
    @Signature("(int)void") MethodType mt01 = mt00.dropParameterTypes(0, 0);
    @Signature("()void") MethodType mt02 = mt00.dropParameterTypes(0, 1);

    // :: error: (methodtype.parameter.index.outofbounds)
    MethodType mt03 = mt00.dropParameterTypes(1, 0);
    // :: error: (methodtype.parameter.index.outofbounds)
    MethodType mt04 = mt00.dropParameterTypes(-1, 0);
    // :: error: (methodtype.parameter.index.outofbounds)
    MethodType mt05 = mt00.dropParameterTypes(0, -1);

    @Signature("(int)void") MethodType mt11 = mt10.dropParameterTypes(1, 6);
    @Signature("(int,double,long)void") MethodType mt12 = mt10.dropParameterTypes(2, 5);
    @Signature("(int,double,byte,long)void") MethodType mt13 = mt10.dropParameterTypes(2, 4);

    // :: error: (methodtype.parameter.index.outofbounds)
    mt00.dropParameterTypes(iUnknown, 0);
    // :: error: (methodtype.parameter.index.outofbounds)
    mt00.dropParameterTypes(0, iUnknown);
  }
}