package p2;

class SonOfOuter extends p1.Outer {
    void foo() {
        new Inner();   // error: default constructor of Inner is protected
    }
}
