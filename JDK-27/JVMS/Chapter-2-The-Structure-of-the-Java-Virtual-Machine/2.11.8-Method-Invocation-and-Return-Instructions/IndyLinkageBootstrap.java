import java.lang.invoke.CallSite;
import java.lang.invoke.ConstantCallSite;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public class IndyLinkageBootstrap {
    static int calls = 0;
    static CallSite[] sites = new CallSite[4];

    public static CallSite bsm(MethodHandles.Lookup lookup, String name, MethodType type)
            throws Throwable {
        if (!"IndyLinkageState".equals(lookup.lookupClass().getName()))
            throw new BootstrapMethodError("wrong lookup class: " + lookup.lookupClass());
        if (!"call".equals(name))
            throw new BootstrapMethodError("wrong name: " + name);
        if (!MethodType.methodType(String.class).equals(type))
            throw new BootstrapMethodError("wrong type: " + type);
        int n = calls++;
        CallSite cs = new ConstantCallSite(
                lookup.findStatic(IndyLinkageBootstrap.class, "target",
                        MethodType.methodType(String.class)));
        sites[n] = cs;
        return cs;
    }

    public static String target() { return "indy"; }
}
