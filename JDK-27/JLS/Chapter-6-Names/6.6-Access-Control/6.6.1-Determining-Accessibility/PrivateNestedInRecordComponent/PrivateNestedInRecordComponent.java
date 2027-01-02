/*
 * @test
 * @summary JLS 6.6.1 (Java SE 27): access to a private member is permitted in
 *          the record component list of the top level record class that
 *          encloses the declaration of the member.
 * @run main PrivateNestedInRecordComponent
 */

public record PrivateNestedInRecordComponent(PrivateNestedInRecordComponent.PrivateRec c) {
    private record PrivateRec(int x) {}

    public static void main(String[] args) {
        PrivateNestedInRecordComponent r = new PrivateNestedInRecordComponent(new PrivateRec(5));
        if (r.c().x() != 5) throw new AssertionError("private nested type in record component list");
        System.out.println("PASS");
    }
}
