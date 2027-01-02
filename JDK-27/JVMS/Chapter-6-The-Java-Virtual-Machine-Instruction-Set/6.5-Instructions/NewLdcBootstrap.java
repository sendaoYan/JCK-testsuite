import java.lang.invoke.MethodHandles;

// Bootstrap method for the ldc dynamic constant (condy) test.
public class NewLdcBootstrap {
    public static Object condy(MethodHandles.Lookup lookup, String name, Class<?> type) {
        return name + ":" + type.getName();
    }
}
