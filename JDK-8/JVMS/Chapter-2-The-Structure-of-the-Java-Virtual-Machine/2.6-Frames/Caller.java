// Compile-time Caller: its class file holds symbolic references to Lib.f()
// and to Missing.g() in an unexecuted branch.
public class Caller {
    public static int call() { return Lib.f(); }
    public static int branch(boolean flag) { if (flag) return Missing.g(); return 0; }
}
