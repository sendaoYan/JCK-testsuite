/*
 * @test
 * @summary JLS 10: an array is an object and may be assigned to a variable of
 *          type Object; all methods of class Object may be invoked on an array;
 *          Class objects of arrays with different element types are distinct.
 * @run main ArrayIsObject
 */

public class ArrayIsObject {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) {
        int[] ia = new int[] { 1, 2, 3 };
        Object o = ia;   // an array may be assigned to Object
        check(o == ia, "array is assignable to Object");
        check(ia instanceof Object, "array is an Object");

        // All methods of class Object may be invoked on an array.
        Class<?> c = ia.getClass();
        check(c == int[].class, "getClass returns the array class");
        int h = ia.hashCode();
        String s = ia.toString();
        check(h == ia.hashCode(), "hashCode consistent");
        check(s != null && s.startsWith("["), "toString describes the array: " + s);
        check(ia.equals(ia), "equals reflexive");
        check(!ia.equals(new int[] { 1, 2, 3 }), "arrays use identity equals");
        check(c.getName().equals("[I"), "runtime type signature of int[]");

        // Different element types have different Class objects.
        Class<?> intArr = int[].class;
        Class<?> strArr = String[].class;
        Class<?> objArr = Object[].class;
        Class<?> int2d = int[][].class;
        check(intArr != strArr, "int[] and String[] have distinct Class objects");
        check(intArr != objArr, "int[] and Object[] have distinct Class objects");
        check(intArr != int2d, "int[] and int[][] have distinct Class objects");
        check(!intArr.equals(strArr), "distinct array classes are not equal");
        check(intArr.getComponentType() == int.class, "int[] component type is int");
        check(strArr.getComponentType() == String.class, "String[] component type is String");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
