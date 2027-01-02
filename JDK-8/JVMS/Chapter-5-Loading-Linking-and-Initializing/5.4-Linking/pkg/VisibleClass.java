package pkg;
public class VisibleClass {
    // Package-private method: inaccessible outside package pkg.
    static int hidden() { return 6; }
}
