package p;

public class A {
    public static void main(String[] args) {
        if (A.class.getPackage().getAnnotation(ann.MyAnno.class) == null)
            throw new AssertionError("package annotation not retained");
        System.out.println("PASS");
    }
}
