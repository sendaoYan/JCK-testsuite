/*
 * @test
 * @summary JLS 8.3.1.3 (Java SE 8): a transient field is not part of the
 *          persistent state of an object; when an object is saved and restored
 *          with java.io.Serializable (the example persistence service cited by
 *          the JLS), the transient field is not saved and reads back as its
 *          default value, while non-transient fields are restored.
 * @run main TransientFieldNotSerialized
 */
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class TransientFieldNotSerialized implements Serializable {
    private static final long serialVersionUID = 1L;
    transient int t = 1;
    int n = 2;

    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }
    public static void main(String[] args) throws Exception {
        TransientFieldNotSerialized o = new TransientFieldNotSerialized();
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(bos);
        oos.writeObject(o);
        oos.close();
        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()));
        TransientFieldNotSerialized r = (TransientFieldNotSerialized) ois.readObject();
        ois.close();
        check(r.t == 0, "transient field restored to default 0, got " + r.t);
        check(r.n == 2, "non-transient field restored, got " + r.n);
        System.out.println("PASS (" + passed + " assertions)");
    }
}
