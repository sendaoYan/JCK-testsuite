import java.lang.invoke.CallSite;
import java.lang.invoke.ConstantCallSite;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public class BootstrapHelper {
    public static Object[] seen;

    public static String target() { return "from-bsm"; }

    public static CallSite bsm(MethodHandles.Lookup lookup, String name, MethodType type,
            Class<?> c, MethodHandle mh, MethodType mt, String s,
            int i, long l, float f, double d) throws Throwable {
        seen = new Object[] { name, type, c, mh, mt, s,
                Integer.valueOf(i), Long.valueOf(l), Float.valueOf(f), Double.valueOf(d) };
        MethodHandle t = lookup.findStatic(BootstrapHelper.class, "target",
                MethodType.methodType(String.class));
        return new ConstantCallSite(t);
    }

    public static CallSite bsmSimple(MethodHandles.Lookup lookup, String name, MethodType type) {
        return new ConstantCallSite(MethodHandles.constant(Object.class, null));
    }

    public static CallSite bsmWithClass(MethodHandles.Lookup lookup, String name, MethodType type,
            Class<?> c) {
        return new ConstantCallSite(MethodHandles.constant(Object.class, null));
    }
}
