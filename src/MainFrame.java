import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * GIAO DIỆN CHƯƠNG TRÌNH (phần của Nhật).
 *
 * Mã hóa:  văn bản + khóa DES  -> DES      -> bản mã (Base64)
 *          khóa DES + từ khóa  -> Vigenère -> khóa đã mã hóa
 *          Lưu file bản mã gồm: khóa đã mã hóa + bản mã (KHÔNG lưu khóa DES gốc).
 * Giải mã: khóa đã mã hóa + từ khóa -> giải Vigenère -> khóa DES -> giải DES -> văn bản.
 */
public class MainFrame extends JFrame {

    private static final String KEY_PREFIX = "KHOA_DA_MA_HOA=";
    private static final String DATA_PREFIX = "BAN_MA=";

    private final JTextField desKeyField = new JTextField("BAOMATDE", 12);
    private final JTextField keywordField = new JTextField("KEY", 12);
    private final JTextField encKeyField = new JTextField(12);
    private final JTextArea plainArea = new JTextArea();
    private final JTextArea cipherArea = new JTextArea();
    private final JTextArea logArea = new JTextArea();
    private final JFileChooser chooser = new JFileChooser();

    public MainFrame() {
        super("Đề 13 – Mã hóa văn bản bằng DES, khóa được mã hóa bằng Vigenère");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        Font ui = new Font("Segoe UI", Font.PLAIN, 14);
        Font mono = new Font("Consolas", Font.PLAIN, 13);
        for (JTextField f : new JTextField[]{desKeyField, keywordField, encKeyField}) f.setFont(mono.deriveFont(15f));
        plainArea.setFont(ui);
        cipherArea.setFont(mono);
        logArea.setFont(mono);
        logArea.setEditable(false);
        for (JTextArea a : new JTextArea[]{plainArea, cipherArea}) {
            a.setLineWrap(true);
            a.setWrapStyleWord(a == plainArea);
        }
        plainArea.setText("Xin chào thầy! Đây là văn bản cần bảo vệ của nhóm.");

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.add(buildKeyPanel(), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, buildTextPanel(), titled(new JScrollPane(logArea), "Chi tiết quá trình"));
        split.setResizeWeight(0.6);
        root.add(split, BorderLayout.CENTER);

        setContentPane(root);
        setSize(1100, 760);
        setLocationRelativeTo(null);
        log("Sẵn sàng. Nhập văn bản, khóa DES (8 chữ cái) và từ khóa Vigenère rồi bấm \"Mã hóa\".");
    }

    // ------------------------------------------------------------------ giao diện

    private JPanel buildKeyPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new TitledBorder("Khóa"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;

        addRow(p, g, 0, "Khóa DES (đúng 8 chữ cái):", desKeyField, "Dùng để mã hóa văn bản. Không được lưu ra file.");
        addRow(p, g, 1, "Từ khóa Vigenère (chữ cái):", keywordField, "Bí mật giữa người gửi và người nhận.");
        addRow(p, g, 2, "Khóa DES đã mã hóa Vigenère:", encKeyField, "Được lưu kèm bản mã. Giải mã sẽ dùng ô này.");
        return p;
    }

    private void addRow(JPanel p, GridBagConstraints g, int row, String label, JTextField field, String hint) {
        g.gridy = row;
        g.gridx = 0; g.weightx = 0; g.fill = GridBagConstraints.NONE;
        p.add(new JLabel(label), g);
        g.gridx = 1; g.weightx = 0.4; g.fill = GridBagConstraints.HORIZONTAL;
        p.add(field, g);
        g.gridx = 2; g.weightx = 0.6; g.fill = GridBagConstraints.NONE;
        JLabel h = new JLabel(hint);
        h.setForeground(Color.GRAY);
        p.add(h, g);
    }

    private JPanel buildTextPanel() {
        JButton openPlain = new JButton("Mở file văn bản...");
        JButton savePlain = new JButton("Lưu văn bản...");
        JButton openCipher = new JButton("Mở file bản mã...");
        JButton saveCipher = new JButton("Lưu file bản mã...");
        JButton encrypt = new JButton("Mã hóa  →");
        JButton decrypt = new JButton("←  Giải mã");
        JButton clear = new JButton("Xóa hết");

        encrypt.setFont(encrypt.getFont().deriveFont(Font.BOLD, 15f));
        decrypt.setFont(decrypt.getFont().deriveFont(Font.BOLD, 15f));

        openPlain.addActionListener(e -> openPlainFile());
        savePlain.addActionListener(e -> savePlainFile());
        openCipher.addActionListener(e -> openCipherFile());
        saveCipher.addActionListener(e -> saveCipherFile());
        encrypt.addActionListener(e -> doEncrypt());
        decrypt.addActionListener(e -> doDecrypt());
        clear.addActionListener(e -> {
            plainArea.setText(""); cipherArea.setText(""); encKeyField.setText(""); logArea.setText("");
        });

        JPanel left = column(titled(new JScrollPane(plainArea), "Văn bản gốc (Plaintext)"), openPlain, savePlain);
        JPanel right = column(titled(new JScrollPane(cipherArea), "Bản mã (Base64)"), openCipher, saveCipher);

        JPanel middle = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.insets = new Insets(6, 4, 6, 4); g.fill = GridBagConstraints.HORIZONTAL;
        middle.add(encrypt, g);
        middle.add(decrypt, g);
        middle.add(clear, g);

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH; c.weighty = 1;
        c.gridx = 0; c.weightx = 0.5; p.add(left, c);
        c.gridx = 1; c.weightx = 0;   p.add(middle, c);
        c.gridx = 2; c.weightx = 0.5; p.add(right, c);
        return p;
    }

    private static JPanel column(JComponent main, JButton b1, JButton b2) {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttons.add(b1);
        buttons.add(b2);
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.add(main, BorderLayout.CENTER);
        p.add(buttons, BorderLayout.SOUTH);
        return p;
    }

    private static JComponent titled(JComponent c, String title) {
        c.setBorder(BorderFactory.createTitledBorder(title));
        return c;
    }

    // ------------------------------------------------------------------ mã hóa / giải mã

    private void doEncrypt() {
        try {
            String desKey = desKeyField.getText().trim();
            String keyword = keywordField.getText().trim();
            String text = plainArea.getText();
            if (text.isEmpty()) throw new IllegalArgumentException("Chưa có văn bản để mã hóa.");

            long key64 = TextCipher.keyToLong(desKey);          // kiểm tra đủ 8 chữ cái
            String encKey = Vigenere.encrypt(desKey, keyword);  // mã hóa khóa bằng Vigenère
            String cipher = TextCipher.encrypt(text, desKey);   // mã hóa văn bản bằng DES

            encKeyField.setText(encKey);
            cipherArea.setText(cipher);

            logArea.setText("");
            log("========== MÃ HÓA ==========");
            log("1) Mã hóa khóa bằng Vigenère: \"" + desKey + "\" + từ khóa \"" + keyword + "\"  ->  \"" + encKey + "\"");
            log("2) Khóa DES \"" + desKey + "\" đổi ra hex (8 byte ASCII) = " + TextCipher.hex(key64, 16));
            logSubKeys(key64);
            logBlocks(text, KeySchedule.generate(key64));
            log("5) Bản mã Base64: " + cipher);
            log("=> Lưu file bản mã sẽ lưu \"" + encKey + "\" và bản mã, không lưu khóa DES gốc.");
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void doDecrypt() {
        try {
            String encKey = encKeyField.getText().trim();
            String keyword = keywordField.getText().trim();
            String cipher = cipherArea.getText().trim();
            if (encKey.isEmpty()) throw new IllegalArgumentException("Chưa có khóa DES đã mã hóa (mở file bản mã hoặc nhập vào ô).");
            if (cipher.isEmpty()) throw new IllegalArgumentException("Chưa có bản mã để giải mã.");

            String desKey = Vigenere.decrypt(encKey, keyword);  // lấy lại khóa DES
            String text;
            try {
                text = TextCipher.decrypt(cipher, desKey);
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException(ex.getMessage() + "\nKiểm tra lại từ khóa Vigenère.");
            }

            desKeyField.setText(desKey);
            plainArea.setText(text);

            logArea.setText("");
            log("========== GIẢI MÃ ==========");
            log("1) Giải Vigenère: \"" + encKey + "\" - từ khóa \"" + keyword + "\"  ->  khóa DES \"" + desKey + "\"");
            log("2) Khóa DES hex = " + TextCipher.hex(TextCipher.keyToLong(desKey), 16));
            log("3) Giải DES từng khối với khóa con theo thứ tự ngược K16 .. K1, bỏ phần đệm PKCS5.");
            log("4) Văn bản: " + text);
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void logSubKeys(long key64) {
        long[] k = KeySchedule.generate(key64);
        log("3) 16 khóa con (PC-1 -> dịch vòng -> PC-2), mỗi khóa 48 bit:");
        for (int i = 0; i < 16; i++) {
            log(String.format("     K%-2d = %s", i + 1, TextCipher.hex(k[i], 12)));
        }
    }

    private void logBlocks(String text, long[] subKeys) {
        byte[] raw = text.getBytes(StandardCharsets.UTF_8);
        byte[] padded = TextCipher.pad(raw);
        int blocks = padded.length / 8;
        log("4) Văn bản = " + raw.length + " byte UTF-8, đệm thêm " + (padded.length - raw.length)
                + " byte -> " + blocks + " khối 64 bit. Mã DES từng khối:");
        int show = Math.min(blocks, 8);
        for (int i = 0; i < show; i++) {
            long m = TextCipher.bytesToLong(padded, i * 8);
            long c = DES.encryptBlock(m, subKeys);
            log(String.format("     Khối %-2d: %s  ->  %s", i + 1, TextCipher.hex(m, 16), TextCipher.hex(c, 16)));
        }
        if (blocks > show) log("     ... (còn " + (blocks - show) + " khối)");
    }

    // ------------------------------------------------------------------ file

    private void openPlainFile() {
        File f = choose(false, "vanban.txt");
        if (f == null) return;
        try {
            plainArea.setText(readUtf8(f));
            log("Đã mở văn bản: " + f.getAbsolutePath());
        } catch (IOException ex) {
            error("Không đọc được file: " + ex.getMessage());
        }
    }

    private void savePlainFile() {
        File f = choose(true, "vanban.txt");
        if (f == null) return;
        try {
            Files.write(f.toPath(), plainArea.getText().getBytes(StandardCharsets.UTF_8));
            log("Đã lưu văn bản: " + f.getAbsolutePath());
        } catch (IOException ex) {
            error("Không ghi được file: " + ex.getMessage());
        }
    }

    private void saveCipherFile() {
        if (encKeyField.getText().trim().isEmpty() || cipherArea.getText().trim().isEmpty()) {
            error("Chưa có bản mã. Hãy bấm \"Mã hóa\" trước.");
            return;
        }
        File f = choose(true, "mahoa.txt");
        if (f == null) return;
        String content = KEY_PREFIX + encKeyField.getText().trim() + System.lineSeparator()
                + DATA_PREFIX + cipherArea.getText().trim() + System.lineSeparator();
        try {
            Files.write(f.toPath(), content.getBytes(StandardCharsets.UTF_8));
            log("Đã lưu file bản mã (khóa đã mã hóa + bản mã): " + f.getAbsolutePath());
        } catch (IOException ex) {
            error("Không ghi được file: " + ex.getMessage());
        }
    }

    private void openCipherFile() {
        File f = choose(false, "mahoa.txt");
        if (f == null) return;
        try {
            String encKey = null;
            StringBuilder data = new StringBuilder();
            for (String line : readUtf8(f).split("\\R")) {
                if (line.startsWith(KEY_PREFIX)) encKey = line.substring(KEY_PREFIX.length()).trim();
                else if (line.startsWith(DATA_PREFIX)) data.append(line.substring(DATA_PREFIX.length()).trim());
                else data.append(line.trim());   // file chỉ chứa Base64
            }
            if (encKey != null) encKeyField.setText(encKey);
            cipherArea.setText(data.toString());
            desKeyField.setText("");
            log("Đã mở file bản mã: " + f.getAbsolutePath()
                    + (encKey != null ? "  (khóa đã mã hóa: " + encKey + ")" : "  (file không có khóa, hãy nhập vào ô)"));
            log("Nhập từ khóa Vigenère rồi bấm \"Giải mã\".");
        } catch (IOException ex) {
            error("Không đọc được file: " + ex.getMessage());
        }
    }

    private File choose(boolean save, String defaultName) {
        chooser.setSelectedFile(new File(chooser.getCurrentDirectory(), defaultName));
        int r = save ? chooser.showSaveDialog(this) : chooser.showOpenDialog(this);
        return r == JFileChooser.APPROVE_OPTION ? chooser.getSelectedFile() : null;
    }

    private static String readUtf8(File f) throws IOException {
        String s = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
        return s.startsWith("﻿") ? s.substring(1) : s;   // bỏ BOM nếu có
    }

    // ------------------------------------------------------------------ tiện ích

    private void log(String s) {
        logArea.append(s + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
