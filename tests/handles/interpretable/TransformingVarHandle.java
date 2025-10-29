package interpretable;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;

import org.checkerframework.checker.handles.qual.Accessor;
import org.checkerframework.checker.handles.qual.Interpretable;

public class TransformingVarHandle {
    private static final @Accessor("(int[],int;String)") VarHandle ARRAY = init(fromHex(), toHex());

    @Interpretable
    private static VarHandle init(MethodHandle stringToInt, MethodHandle intToString) {
        try {
            final VarHandle intArrayHandle = MethodHandles.arrayElementVarHandle(int[].class);
            return MethodHandles.filterValue(intArrayHandle, stringToInt, intToString)
                .withInvokeExactBehavior();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Interpretable
    private static MethodHandle toHex() {
        try {
            return MethodHandles.lookup().findStatic(
                Integer.class,
                "toHexString",
                MethodType.methodType(String.class, int.class)
            );
        } catch (NoSuchMethodException | IllegalAccessException e) {
            throw new AssertionError(e);
        }
    }

    @Interpretable
    private static MethodHandle fromHex() {
        MethodHandle parseHex;
        try {
            parseHex = MethodHandles.lookup().findStatic(
                Integer.class,
                "parseInt",
                MethodType.methodType(int.class, String.class, int.class)
            );
        } catch (NoSuchMethodException | IllegalAccessException e) {
            throw new AssertionError(e);
        }
        parseHex = MethodHandles.insertArguments(parseHex, 1, 16);
        return parseHex;
    }

    static void main() {
        final int[] array = new int[1];
        ARRAY.set(array, 0, "ABCDEF");
        String result = (String) ARRAY.getAndAdd(array, 0, "3C4");
        System.out.println((String) ARRAY.get(array, 0));
    }
}
