// Helper types for InvokeRuntimeErrorsTest (JVMS 6.5 invoke* runtime errors).
interface RTIface {
    int m();
    int missing();
    static void sm() { }
}

class RTITarget implements RTIface {
    public int m() { return 5; }
    public int missing() { return 6; }
}

abstract class RTAbs {
    abstract int g();
}
