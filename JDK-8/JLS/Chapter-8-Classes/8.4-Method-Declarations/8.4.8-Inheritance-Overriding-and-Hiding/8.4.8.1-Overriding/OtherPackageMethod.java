package p2;

public class OtherPackageMethod extends p1.AccessBase {
    public void m() throws java.io.IOException {
        throw new java.io.IOException("new method, not an override");
    }
}
