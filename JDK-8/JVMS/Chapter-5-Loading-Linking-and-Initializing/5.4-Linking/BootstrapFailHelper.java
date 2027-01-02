import java.lang.invoke.CallSite;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public class BootstrapFailHelper {
    public static int count;
    public static CallSite bsm(MethodHandles.Lookup lookup, String name, MethodType type) {
        count++;
        throw new RuntimeException("bootstrap boom");
    }
}
