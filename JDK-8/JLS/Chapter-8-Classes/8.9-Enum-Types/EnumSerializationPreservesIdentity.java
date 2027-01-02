/*
 * @test
 * @summary JLS 8.9 (Java SE 8): special treatment by the serialization
 *          mechanism ensures that duplicate enum instances are never created
 *          as a result of deserialization.
 * @run main EnumSerializationPreservesIdentity
 */

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class EnumSerializationPreservesIdentity {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    enum E { A, B }

    enum WithBody {
        A { int f() { return 1; } };
        int f() { return 0; }
    }

    static Object roundTrip(Object o) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(bos);
        oos.writeObject(o);
        oos.close();
        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()));
        Object r = ois.readObject();
        ois.close();
        return r;
    }

    public static void main(String[] args) throws Exception {
        check(roundTrip(E.A) == E.A, "deserialized constant A is the same instance");
        check(roundTrip(E.B) == E.B, "deserialized constant B is the same instance");
        check(roundTrip(WithBody.A) == WithBody.A, "deserialized constant with class body is the same instance");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
