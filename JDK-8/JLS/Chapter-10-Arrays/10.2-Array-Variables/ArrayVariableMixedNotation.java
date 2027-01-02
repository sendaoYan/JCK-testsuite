/*
 * @test
 * @summary JLS 10.2 (Java SE 8, Example 10.2-2): bracket pairs may appear on both
 *          the type and in declarators; the array type is the combination of the
 *          element type, declarator brackets, and type brackets; annotations on
 *          array dimensions attach to the corresponding array type.
 * @run main ArrayVariableMixedNotation
 */
import java.lang.annotation.*;
import java.lang.reflect.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE_USE)
@interface A {}

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE_USE)
@interface B {}

public class ArrayVariableMixedNotation {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    int[] m()[] { return new int[1][2]; }         // return type is int[][]
    int @A [] @B [] y;                            // outer dimension @A, inner @B
    int @A [] f @B [];                            // declarator dimension @B is outermost
    int @A [] g() @B [] { return new int[1][2]; } // method declarator dimension @B is outermost

    public static void main(String[] args) throws Exception {
        byte[] rowvector, colvector, matrix[];
        rowvector = new byte[1];
        colvector = new byte[2];
        matrix = new byte[3][];
        check(rowvector.getClass() == byte[].class && rowvector.length == 1, "rowvector is byte[]");
        check(colvector.getClass() == byte[].class && colvector.length == 2, "colvector is byte[]");
        check(matrix.getClass() == byte[][].class && matrix.length == 3, "matrix is byte[][]");

        float[][] f[][], g[][][], h[];
        f = new float[2][3][][];
        g = new float[2][3][4][][];
        h = new float[2][3][];
        check(f.getClass() == float[][][][].class && f.length == 2 && f[0].length == 3,
              "f is float[][][][]");
        check(g.getClass() == float[][][][][].class && g.length == 2
                  && g[0].length == 3 && g[0][0].length == 4,
              "g is float[][][][][]");
        check(h.getClass() == float[][][].class && h.length == 2 && h[0].length == 3,
              "h is float[][][]");

        // Method return type with brackets after the parameter list: int[] m()[] == int[][].
        check(ArrayVariableMixedNotation.class.getDeclaredMethod("m").getReturnType() == int[][].class,
              "int[] m()[] returns int[][]");

        // Annotated array dimensions: type brackets are outermost, declarator brackets wrap them.
        AnnotatedType yt = ArrayVariableMixedNotation.class.getDeclaredField("y").getAnnotatedType();
        check(yt instanceof AnnotatedArrayType, "y is an array type");
        check(hasAnn(yt, A.class) && hasAnn(component(yt), B.class), "y: @A outer, @B inner");
        AnnotatedType ft = ArrayVariableMixedNotation.class.getDeclaredField("f").getAnnotatedType();
        check(ft instanceof AnnotatedArrayType, "f is an array type");
        check(hasAnn(ft, B.class) && hasAnn(component(ft), A.class), "f: @B outer, @A inner");
        AnnotatedType gt = ArrayVariableMixedNotation.class.getDeclaredMethod("g").getAnnotatedReturnType();
        check(gt instanceof AnnotatedArrayType, "g return is an array type");
        check(hasAnn(gt, B.class) && hasAnn(component(gt), A.class), "g: @B outer, @A inner");

        System.out.println("PASS (" + passed + " assertions)");
    }

    static AnnotatedType component(AnnotatedType t) {
        return ((AnnotatedArrayType) t).getAnnotatedGenericComponentType();
    }

    static boolean hasAnn(AnnotatedType t, Class<? extends Annotation> ann) {
        for (Annotation a : t.getAnnotations()) {
            if (a.annotationType() == ann) return true;
        }
        return false;
    }
}
