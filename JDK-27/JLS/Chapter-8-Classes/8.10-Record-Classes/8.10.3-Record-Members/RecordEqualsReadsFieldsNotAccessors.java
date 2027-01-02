/*
 * @test
 * @summary JLS 8.10.3: equals, hashCode, and toString are determined by the
 *          values of the component fields directly, not by invoking explicit
 *          accessor methods (the SmallPoint example).
 * @run main RecordEqualsReadsFieldsNotAccessors
 */

public record RecordEqualsReadsFieldsNotAccessors(int x, int y) {
    public int x() { return this.x < 100 ? this.x : 100; }
    public int y() { return this.y < 100 ? this.y : 100; }

    public static void main(String[] args) {
        RecordEqualsReadsFieldsNotAccessors p1 = new RecordEqualsReadsFieldsNotAccessors(200, 300);
        RecordEqualsReadsFieldsNotAccessors p2 = new RecordEqualsReadsFieldsNotAccessors(200, 300);
        if (!p1.equals(p2)) throw new AssertionError("same component fields must be equal");
        if (p1.hashCode() != p2.hashCode()) throw new AssertionError("hashCode must read fields");
        if (!"RecordEqualsReadsFieldsNotAccessors[x=200, y=300]".equals(p1.toString()))
            throw new AssertionError("toString must read fields: " + p1);
        RecordEqualsReadsFieldsNotAccessors p3 = new RecordEqualsReadsFieldsNotAccessors(p1.x(), p1.y());
        if (p3.x() != 100 || p3.y() != 100) throw new AssertionError("clipped accessor values");
        if (p1.equals(p3)) throw new AssertionError("equals must not use accessor values");
        System.out.println("PASS");
    }
}
