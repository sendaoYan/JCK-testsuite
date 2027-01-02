/*
 * @test
 * @summary JLS 14.7 (Java SE 8): there is no restriction against using the
 *          same identifier as a label and as the name of a local variable, and
 *          a label identifier does not obscure a local variable with the same
 *          name (Example 14.7-1); the same label identifier may also be used
 *          in sibling statements.
 * @run main LabelSameNameAsLocalVariable
 */

public class LabelSameNameAsLocalVariable {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    char[] value;
    int offset;
    int count;

    static class TestString {
        char[] value;
        int offset;
        int count;

        TestString(String s) {
            this(s.toCharArray());
        }

        TestString(char[] value) {
            this.value = value;
            this.offset = 0;
            this.count = value.length;
        }
    }

    // Example 14.7-1: the label i has the same name as the local variable i.
    int indexOf(TestString str, int fromIndex) {
        char[] v1 = value, v2 = str.value;
        int max = offset + (count - str.count);
        int start = offset + ((fromIndex < 0) ? 0 : fromIndex);
    i:
        for (int i = start; i <= max; i++) {
            int n = str.count, j = i, k = str.offset;
            while (n-- != 0) {
                if (v1[j++] != v2[k++])
                    continue i;
            }
            return i - offset;
        }
        return -1;
    }

    static void siblingLabels() {
        l: { }
        l: { }
    }

    public static void main(String[] args) {
        LabelSameNameAsLocalVariable t = new LabelSameNameAsLocalVariable();
        t.value = "abc".toCharArray();
        t.offset = 0;
        t.count = t.value.length;

        check(t.indexOf(new TestString("bc"), 0) == 1, "indexOf abc/bc from 0 is 1");
        check(t.indexOf(new TestString("bc"), 2) == -1, "indexOf abc/bc from 2 is -1");
        check(t.indexOf(new TestString("abc"), 0) == 0, "indexOf abc/abc from 0 is 0");
        check(t.indexOf(new TestString("d"), 0) == -1, "indexOf abc/d is -1");

        siblingLabels();
        System.out.println("PASS (" + passed + " assertions)");
    }
}
