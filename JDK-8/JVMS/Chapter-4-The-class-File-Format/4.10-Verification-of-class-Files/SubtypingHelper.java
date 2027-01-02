public class SubtypingHelper {
    public interface Iface { int m(); }
    public static class Impl implements Iface {
        public int m() { return 5; }
    }
    public static int takeObjects(Object[] a) { return a == null ? -1 : a.length; }
    public static int takeLongs(long[] a) { return a == null ? -1 : a.length; }
    public static int takeCloneable(Cloneable c) { return c == null ? -1 : 1; }
    public static int takeSerializable(java.io.Serializable s) { return s == null ? -1 : 1; }
    public static int takeObject(Object o) { return o == null ? -1 : 1; }
    public static int takeIface(Iface i) { return i == null ? -1 : i.m(); }
}
