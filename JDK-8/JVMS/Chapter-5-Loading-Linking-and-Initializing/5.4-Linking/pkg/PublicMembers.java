package pkg;
public class PublicMembers {
    public static int pub = 1;
    static int pkgField = 2;
    static int pkgMethod() { return 3; }
    protected static int protField = 4;
    protected int protInst = 5;
    protected int protMethod() { return 6; }
    public PublicMembers() { }
}
