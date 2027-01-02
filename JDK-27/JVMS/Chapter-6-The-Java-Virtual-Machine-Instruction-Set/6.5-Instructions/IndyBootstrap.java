import java.lang.invoke.*;

public class IndyBootstrap {
    static int calls;

    public static CallSite bsm(MethodHandles.Lookup lookup, String name, MethodType type)
            throws Throwable {
        calls++;
        // JVMS 5.4.3.6: the bootstrap method receives the lookup class that
        // declared the invokedynamic, the invocation name, and the call site
        // MethodType.
        if (!"IndyOps".equals(lookup.lookupClass().getName()))
            throw new BootstrapMethodError("wrong lookup class: " + lookup.lookupClass());
        if (!"call".equals(name))
            throw new BootstrapMethodError("wrong name: " + name);
        if (!MethodType.methodType(String.class).equals(type))
            throw new BootstrapMethodError("wrong type: " + type);
        return new ConstantCallSite(
            lookup.findStatic(IndyBootstrap.class, "target", MethodType.methodType(String.class)));
    }

    public static String target() { return "indy"; }
}
