package q;
import pkg.PublicMembers;
public class ProtSub extends PublicMembers {
    public int getProtected() {
        protInst = 5;
        return protField + protInst + protMethod();
    }
}
