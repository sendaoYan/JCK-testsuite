interface MainIface {
    default void main() {
        System.out.println("DEFAULT-MAIN-OK");
    }
}

public class DefaultMainIface implements MainIface {
}
