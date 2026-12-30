package psb2;

import psb1.Base;

public class Sub extends Base {
    // A subclass may read a protected static member through the base type
    // name: the subclass-type restriction of JLS 6.6.2.1 applies only to
    // instance members, not to static members.
    public static int viaBase() { return Base.k; }
}
