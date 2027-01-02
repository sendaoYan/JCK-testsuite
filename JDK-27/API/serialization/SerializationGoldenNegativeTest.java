/*
 * @test
 * @summary W3-B 负向自检：改错黄金字节流必须被检出——值字节漂移被 equals 拒收、
 *          类描述符类名被篡改导致反序列化抛异常、不可序列化类型无 SUID 且直接
 *          序列化抛 NotSerializableException。证明黄金校验不是真空断言。
 * @run main SerializationGoldenNegativeTest
 */

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamClass;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.List;

public class SerializationGoldenNegativeTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static byte[] golden(String name) {
        String dir = System.getProperty("test.src");
        if (dir == null) dir = ".";
        try {
            StringBuilder sb = new StringBuilder();
            for (String line : Files.readAllLines(Paths.get(dir, "golden", name + ".b64"))) {
                sb.append(line.trim());
            }
            return Base64.getDecoder().decode(sb.toString());
        } catch (java.io.IOException e) {
            throw new AssertionError("cannot read golden file " + name + ": " + e);
        }
    }

    static byte[] flip(byte[] b, int index) {
        byte[] c = b.clone();
        c[index] ^= 0x01; // 翻转最低位
        return c;
    }

    // 返回反序列化结果；失败时返回抛出的异常对象（用于断言“被拒收”）。
    static Object deserializeOrNull(byte[] b) {
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(b))) {
            return ois.readObject();
        } catch (Exception e) {
            return e;
        }
    }

    public static void main(String[] args) {
        // 1. 值漂移：翻转 Date 时间戳最低字节（最后 1 字节是 endblock 0x78，前一字节是时间低字节）。
        byte[] dg = golden("Date");
        Object r = deserializeOrNull(flip(dg, dg.length - 2));
        check(r instanceof Date, "Date value corruption still deserializes to a Date");
        check(((Date) r).getTime() != 1700000000123L,
              "Date value corruption is detectable (time " + ((Date) r).getTime() + " != 1700000000123)");

        // 2. 集合元素漂移：翻转 ArrayList 末元素 "gamma" 的倒数第 2 个字符 'm' → "gamla"。
        byte[] ag = golden("ArrayList");
        Object ar = deserializeOrNull(flip(ag, ag.length - 3));
        check(ar instanceof List, "ArrayList corruption still deserializes to a List");
        List<String> want = new ArrayList<String>(Arrays.asList("alpha", "beta", "gamma"));
        check(!want.equals(ar), "ArrayList corruption is detectable (list differs from golden)");

        // 3. 类描述符篡改：改类名 "java.util.Date" 首字符（偏移 8）→ 反序列化必须抛异常。
        byte[] dg2 = golden("Date");
        Object e = deserializeOrNull(flip(dg2, 8));
        check(e instanceof IOException || e instanceof ClassNotFoundException,
              "corrupted class descriptor name is rejected (result: "
              + (e == null ? "null" : e.getClass().getName()) + ")");

        // 4. 不可序列化类型：ObjectStreamClass.lookup 返回 null（无 SUID），直接序列化抛
        //    NotSerializableException——验证“不可序列化”不会静默 PASS。
        check(ObjectStreamClass.lookup(Object.class) == null,
              "non-Serializable Object has no ObjectStreamClass descriptor (lookup == null)");
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            new ObjectOutputStream(bos).writeObject(new Object());
            check(false, "serializing non-Serializable Object must throw NotSerializableException");
        } catch (NotSerializableException nse) {
            check(true, "serializing non-Serializable Object throws NotSerializableException");
        } catch (IOException ioe) {
            check(false, "unexpected IOException while serializing Object: " + ioe);
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
