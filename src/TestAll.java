import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Random;

/**
 * KIỂM THỬ: so với ví dụ chuẩn đã giải tay ở giữa kỳ và với thư viện DES có sẵn của Java.
 * Chạy: java -cp out TestAll
 */
public class TestAll {
    static int pass = 0, fail = 0;

    static void check(String name, Object got, Object want) {
        if (got.equals(want)) { pass++; System.out.println("  ĐẠT  " + name + " = " + got); }
        else { fail++; System.out.println("  SAI  " + name + ": được " + got + ", cần " + want); }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("1) Ví dụ chuẩn (bài giải tay giữa kỳ)");
        long k = 0x133457799BBCDFF1L;
        long[] sub = KeySchedule.generate(k);
        check("K1", TextCipher.hex(sub[0], 12), "1B02EFFC7072");
        check("K2", TextCipher.hex(sub[1], 12), "79AED9DBC9E5");
        long c = DES.encryptBlock(0x0123456789ABCDEFL, sub);
        check("C", TextCipher.hex(c, 16), "85E813540F0AB405");
        check("Giải mã C", TextCipher.hex(DES.decryptBlock(c, sub), 16), "0123456789ABCDEF");

        System.out.println("2) Vigenère");
        check("BAOMATDE + KEY", Vigenere.encrypt("BAOMATDE", "KEY"), "LEMWERNI");
        check("Giải LEMWERNI", Vigenere.decrypt("LEMWERNI", "KEY"), "BAOMATDE");
        check("Giữ chữ thường", Vigenere.encrypt("baoMatDe", "key"), "lemWerNi");

        System.out.println("3) Văn bản tiếng Việt: mã hóa rồi giải mã");
        String text = "Xin chào thầy! Đề 13: khóa Vigenère, văn bản DES.";
        String enc = TextCipher.encrypt(text, "BAOMATDE");
        check("Giải mã ra lại", TextCipher.decrypt(enc, "BAOMATDE"), text);
        check("Văn bản 'nhu' (đệm 5 byte)", TextCipher.decrypt(TextCipher.encrypt("nhu", "Abcdefgh"), "Abcdefgh"), "nhu");
        check("Đúng 8 byte (thêm cả khối đệm)", Base64.getDecoder().decode(TextCipher.encrypt("12345678", "Abcdefgh")).length, 16);

        System.out.println("4) So với javax.crypto DES/ECB/PKCS5Padding (200 lần ngẫu nhiên)");
        Random rnd = new Random(13);
        int same = 0;
        for (int t = 0; t < 200; t++) {
            char[] key = new char[8];
            for (int i = 0; i < 8; i++) key[i] = (char) ((rnd.nextBoolean() ? 'A' : 'a') + rnd.nextInt(26));
            String desKey = new String(key);
            byte[] msg = new byte[rnd.nextInt(60)];
            for (int i = 0; i < msg.length; i++) msg[i] = (byte) (32 + rnd.nextInt(95));
            String m = new String(msg, StandardCharsets.US_ASCII);

            Cipher jc = Cipher.getInstance("DES/ECB/PKCS5Padding");
            jc.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(desKey.getBytes(StandardCharsets.US_ASCII), "DES"));
            String want = Base64.getEncoder().encodeToString(jc.doFinal(msg));
            if (TextCipher.encrypt(m, desKey).equals(want)) same++;
        }
        check("Số lần trùng khớp với Java", same, 200);

        System.out.println("5) Báo lỗi khi nhập sai");
        expectError("Khóa 7 ký tự", () -> TextCipher.encrypt("abc", "ABCDEFG"));
        expectError("Khóa có số", () -> TextCipher.encrypt("abc", "ABCD1234"));
        expectError("Từ khóa rỗng", () -> Vigenere.encrypt("BAOMATDE", ""));
        expectError("Sai từ khóa Vigenère", () -> TextCipher.decrypt(enc, Vigenere.decrypt(Vigenere.encrypt("BAOMATDE", "KEY"), "KEZ")));

        System.out.println("\nKết quả: " + pass + " đạt, " + fail + " sai");
        if (fail > 0) System.exit(1);
    }

    static void expectError(String name, Runnable r) {
        try {
            r.run();
            fail++;
            System.out.println("  SAI  " + name + ": lẽ ra phải báo lỗi");
        } catch (IllegalArgumentException e) {
            pass++;
            System.out.println("  ĐẠT  " + name + " -> báo lỗi: " + e.getMessage());
        }
    }
}
