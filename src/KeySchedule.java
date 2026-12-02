/**
 * SINH 16 KHÓA CON CỦA DES (phần của Tiến).
 *
 * Khóa K 64 bit  --PC-1-->  56 bit  --chia đôi-->  C0, D0 (mỗi nửa 28 bit)
 * Vòng i: dịch vòng trái C, D (1 hoặc 2 bit)  --ghép CD, PC-2-->  Ki (48 bit)
 *
 * Quy ước đánh số bit giống trong bảng DES: bit 1 là bit TRÁI NHẤT (bit cao nhất).
 */
public class KeySchedule {

    /** PC-1: chọn 56 bit từ 64 bit khóa, bỏ 8 bit chẵn lẻ (8, 16, ..., 64). */
    static final int[] PC1 = {
        57, 49, 41, 33, 25, 17,  9,
         1, 58, 50, 42, 34, 26, 18,
        10,  2, 59, 51, 43, 35, 27,
        19, 11,  3, 60, 52, 44, 36,
        63, 55, 47, 39, 31, 23, 15,
         7, 62, 54, 46, 38, 30, 22,
        14,  6, 61, 53, 45, 37, 29,
        21, 13,  5, 28, 20, 12,  4
    };

    /** PC-2: chọn 48 bit từ 56 bit của CD (bỏ bit 9, 18, 22, 25, 35, 38, 43, 54). */
    static final int[] PC2 = {
        14, 17, 11, 24,  1,  5,
         3, 28, 15,  6, 21, 10,
        23, 19, 12,  4, 26,  8,
        16,  7, 27, 20, 13,  2,
        41, 52, 31, 37, 47, 55,
        30, 40, 51, 45, 33, 48,
        44, 49, 39, 56, 34, 53,
        46, 42, 50, 36, 29, 32
    };

    /** Số bit dịch vòng trái ở mỗi vòng: vòng 1, 2, 9, 16 dịch 1 bit, còn lại 2 bit (tổng 28). */
    static final int[] SHIFTS = {1, 1, 2, 2, 2, 2, 2, 2, 1, 2, 2, 2, 2, 2, 2, 1};

    /**
     * Hàm tra bảng hoán vị dùng chung cho mọi bảng (PC-1, PC-2, IP, E, P, IP^-1).
     * Số trong bảng = thứ tự bit cần lấy ở đầu vào (bit 1 là bit trái nhất).
     *
     * @param in      dữ liệu vào, nằm ở các bit thấp của số long
     * @param inBits  độ dài dữ liệu vào (64, 56 hoặc 32)
     * @param table   bảng tra
     * @return        dữ liệu ra, dài table.length bit
     */
    public static long permute(long in, int inBits, int[] table) {
        long out = 0;
        for (int pos : table) {
            long bit = (in >>> (inBits - pos)) & 1L;   // lấy bit thứ "pos"
            out = (out << 1) | bit;                    // nối vào cuối kết quả
        }
        return out;
    }

    /** Dịch vòng trái một nửa 28 bit đi s bit: bit rơi ra ở đầu quay về cuối. */
    static int rotateLeft28(int half, int s) {
        return ((half << s) | (half >>> (28 - s))) & 0x0FFFFFFF;
    }

    /** Sinh 16 khóa con K1..K16 (mỗi khóa 48 bit) từ khóa 64 bit. */
    public static long[] generate(long key64) {
        long k56 = permute(key64, 64, PC1);           // 64 -> 56 bit
        int c = (int) (k56 >>> 28) & 0x0FFFFFFF;      // 28 bit đầu = C0
        int d = (int) (k56 & 0x0FFFFFFF);             // 28 bit sau = D0

        long[] subKeys = new long[16];
        for (int i = 0; i < 16; i++) {
            c = rotateLeft28(c, SHIFTS[i]);
            d = rotateLeft28(d, SHIFTS[i]);
            long cd = ((long) c << 28) | d;           // ghép lại 56 bit
            subKeys[i] = permute(cd, 56, PC2);        // 56 -> 48 bit = Ki
        }
        return subKeys;
    }
}
