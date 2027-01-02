package pkg2;
import pkg.Base;
public class Sub2 extends Base {
    // Same signature, different package: does not override pkg.Base.m.
    int m() { return 3; }
}
