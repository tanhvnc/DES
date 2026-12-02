/**
 * MÃ HÓA KHÓA DES BẰNG VIGENÈRE (phần của Linh).
 *
 * Vigenère cổ điển trên 26 chữ cái: A=0, B=1, ..., Z=25.
 *   Mã hóa:  C = (P + K) mod 26
 *   Giải mã: P = (C - K) mod 26
 * Từ khóa được lặp lại cho đủ độ dài. Chữ hoa giữ hoa, chữ thường giữ thường.
 *
 * Ví dụ: khóa DES "BAOMATDE", từ khóa "KEY"  ->  "LEMWERNI".
 */
public class Vigenere {

    public static String encrypt(String plain, String keyword) {
        return shift(plain, keyword, +1);
    }

    public static String decrypt(String cipher, String keyword) {
        return shift(cipher, keyword, -1);
    }

    /** sign = +1 để mã hóa (cộng), -1 để giải mã (trừ). */
    static String shift(String text, String keyword, int sign) {
        if (!isLetters(keyword)) {
            throw new IllegalArgumentException("Từ khóa Vigenère chỉ được gồm chữ cái A-Z, a-z và không được để trống.");
        }
        if (!isLetters(text)) {
            throw new IllegalArgumentException("Khóa DES chỉ được gồm chữ cái A-Z, a-z (Vigenère làm việc trên 26 chữ cái).");
        }
        String kw = keyword.toUpperCase();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            char base = Character.isUpperCase(ch) ? 'A' : 'a';
            int p = ch - base;                          // chữ -> số 0..25
            int k = kw.charAt(i % kw.length()) - 'A';   // chữ khóa lặp lại
            int c = ((p + sign * k) % 26 + 26) % 26;    // cộng/trừ rồi mod 26
            sb.append((char) (base + c));               // số -> chữ
        }
        return sb.toString();
    }

    /** Chuỗi khác rỗng và chỉ gồm chữ cái tiếng Anh. */
    public static boolean isLetters(String s) {
        return s != null && !s.isEmpty() && s.matches("[A-Za-z]+");
    }
}
