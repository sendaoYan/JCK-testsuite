package b;

public class B extends a.A {
    public int bCalls;
    void m() { bCalls++; }
    public void callOwn() { m(); }
}
