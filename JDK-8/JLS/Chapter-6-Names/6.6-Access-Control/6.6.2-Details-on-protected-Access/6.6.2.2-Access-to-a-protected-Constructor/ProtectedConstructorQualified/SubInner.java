package pcq2;

import pcq1.Outer;

public class SubInner extends Outer.Inner {
    public SubInner(Outer o, int v) {
        o.super(v);   // qualified superclass constructor invocation
    }
}
