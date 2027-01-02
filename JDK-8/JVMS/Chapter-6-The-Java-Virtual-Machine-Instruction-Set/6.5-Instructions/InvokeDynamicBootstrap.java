import java.lang.invoke.CallSite;
import java.lang.invoke.ConstantCallSite;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

// Bootstrap methods for InvokeDynamicOpsTest (JVMS 5.4.3.6 / 6.5 invokedynamic).
public class InvokeDynamicBootstrap {
    static int argsCalls;
    static Class<?> seenLookupClass;
    static String seenName;
    static MethodType seenType;
    static int seenInt;
    static long seenLong;
    static String seenString;
    static float seenFloat;
    static double seenDouble;

    static final RuntimeException failure = new IllegalStateException("bsm failure");
    static int countCalls;
    static final CallSite[] sites = new CallSite[4];

    public static CallSite bsmArgs(MethodHandles.Lookup lookup, String name, MethodType type,
            int i, long j, String s, float f, double d) throws Throwable {
        argsCalls++;
        seenLookupClass = lookup.lookupClass();
        seenName = name;
        seenType = type;
        seenInt = i;
        seenLong = j;
        seenString = s;
        seenFloat = f;
        seenDouble = d;
        return new ConstantCallSite(lookup.findStatic(InvokeDynamicBootstrap.class, "fortyTwo",
                MethodType.methodType(int.class)));
    }

    public static int fortyTwo() { return 42; }

    public static CallSite bsmThrow(MethodHandles.Lookup lookup, String name, MethodType type) {
        throw failure;
    }

    public static Object bsmNonCallSite(MethodHandles.Lookup lookup, String name, MethodType type) {
        return "not a callsite";
    }

    public static Object bsmNull(MethodHandles.Lookup lookup, String name, MethodType type) {
        return null;
    }

    public static CallSite bsmBadTarget(MethodHandles.Lookup lookup, String name, MethodType type)
            throws Throwable {
        return new ConstantCallSite(lookup.findStatic(InvokeDynamicBootstrap.class, "returnsLong",
                MethodType.methodType(long.class)));
    }

    public static long returnsLong() { return 1L; }

    public static CallSite bsmCount(MethodHandles.Lookup lookup, String name, MethodType type)
            throws Throwable {
        CallSite cs = new ConstantCallSite(lookup.findStatic(InvokeDynamicBootstrap.class, "five",
                MethodType.methodType(int.class)));
        sites[countCalls++] = cs;
        return cs;
    }

    public static int five() { return 5; }
}
