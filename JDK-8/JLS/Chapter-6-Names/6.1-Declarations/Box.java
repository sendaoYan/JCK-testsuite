package ngc;

public class Box<T> {
    public static int sv = 1;
    public T value;
    public Box() { }
    public Box(T v) { value = v; }
    public static int make() { return 2; }
    public class Inner {
        public Box outer() { return Box.this; }
    }
}
