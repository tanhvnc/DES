import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * MÃ HÓA / GIẢI MÃ CẢ VĂN BẢN BẰNG DES (phần của Linh).
 *
 * Văn bản  --UTF-8-->  dãy byte  --đệm PKCS5 cho đủ bội số 8-->  chia khối 8 byte (64 bit)
 *          --DES từng khối (chế độ ECB)-->  ghép lại  --Base64-->  chuỗi bản mã in được.
 * Giải mã đi ngược lại các bước trên.
 */
public class TextCipher {

    /** Khóa DES nhập vào phải đúng 8 chữ cái = 8 byte = 64 bit. */
    public static long keyToLong(String desKey) {
        if (desKey == null || desKey.length() != 8 || !Vigenere.isLetters(desKey)) {
            throw new IllegalArgumentException("Khóa DES phải gồm đúng 8 chữ cái A-Z, a-z (8 byte = 64 bit).");
        }
        return bytesToLong(desKey.getBytes(StandardCharsets.US_ASCII), 0);
    }

    public static String encrypt(String text, String desKey) {
        long[] subKeys = KeySchedule.generate(keyToLong(desKey));
        byte[] data = pad(text.getBytes(StandardCharsets.UTF_8));
        byte[] out = new byte[data.length];
        for (int i = 0; i < data.length; i += 8) {
            long block = bytesToLong(data, i);
            longToBytes(DES.encryptBlock(block, subKeys), out, i);
        }
        return Base64.getEncoder().encodeToString(out);
    }

    public static String decrypt(String base64, String desKey) {
        long[] subKeys = KeySchedule.generate(keyToLong(desKey));
        byte[] data;
        try {
            data = Base64.getDecoder().decode(base64.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Bản mã không phải chuỗi Base64 hợp lệ.");
        }
        if (data.length == 0 || data.length % 8 != 0) {
            throw new IllegalArgumentException("Bản mã phải có độ dài là bội số của 8 byte.");
        }
        byte[] out = new byte[data.length];
        for (int i = 0; i < data.length; i += 8) {
            long block = bytesToLong(data, i);
            longToBytes(DES.decryptBlock(block, subKeys), out, i);
        }
        return new String(unpad(out), StandardCharsets.UTF_8);
    }

    /** Đệm PKCS5: thiếu n byte thì thêm n byte có giá trị n (đủ 8 byte rồi vẫn thêm 8 byte 08). */
    static byte[] pad(byte[] data) {
        int n = 8 - data.length % 8;
        byte[] out = new byte[data.length + n];
        System.arraycopy(data, 0, out, 0, data.length);
        for (int i = data.length; i < out.length; i++) out[i] = (byte) n;
        return out;
    }

    /** Bỏ phần đệm. Phần đệm sai nghĩa là sai khóa hoặc bản mã bị sửa. */
    static byte[] unpad(byte[] data) {
        int n = data[data.length - 1] & 0xFF;
        if (n < 1 || n > 8) throw new IllegalArgumentException("Giải mã thất bại: sai khóa hoặc bản mã bị hỏng.");
        for (int i = data.length - n; i < data.length; i++) {
            if ((data[i] & 0xFF) != n) throw new IllegalArgumentException("Giải mã thất bại: sai khóa hoặc bản mã bị hỏng.");
        }
        byte[] out = new byte[data.length - n];
        System.arraycopy(data, 0, out, 0, out.length);
        return out;
    }

    /** 8 byte -> một số long 64 bit (byte đầu là 8 bit trái nhất). */
    static long bytesToLong(byte[] b, int off) {
        long v = 0;
        for (int i = 0; i < 8; i++) v = (v << 8) | (b[off + i] & 0xFF);
        return v;
    }

    static void longToBytes(long v, byte[] b, int off) {
        for (int i = 7; i >= 0; i--) {
            b[off + i] = (byte) v;
            v >>>= 8;
        }
    }

    /** In số dạng hex có đủ số chữ số, ví dụ hex(0x1B02EFFC7072L, 12). */
    public static String hex(long v, int digits) {
        String s = Long.toHexString(v).toUpperCase();
        while (s.length() < digits) s = "0" + s;
        return s;
    }
}
