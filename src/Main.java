import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import java.util.Queue;

public class Main extends JFrame {

    private static final String USERNAME_VALID = "deril";
    private static final String PASSWORD_VALID = "1122";

    // 1. VARIABEL, TIPE DATA, DAN ARRAY
    private static final String[] KATEGORI_KEUANGAN = {
            "Tabungan & Dana Darurat",
            "Investasi",
            "Tagihan & Kebutuhan Pokok"
    };

    private static final String[] KATEGORI_GAYA_HIDUP = {
            "Kopi, Kuliner & Nongkrong",
            "Hiburan & Streaming",
            "Fashion & Kesehatan"
    };

    private static final double BATAS_GAYA_HIDUP_PERSEN = 30.0;

    private double totalKeuangan = 0.0;
    private double totalGayaHidup = 0.0;

    // 5. OOP
    abstract static class PosTransaksi {
        private final String namaItem;
        private final String subKategori;
        private final double nominal;

        PosTransaksi(String namaItem, String subKategori, double nominal) {
            this.namaItem = namaItem;
            this.subKategori = subKategori;
            this.nominal = nominal;
        }

        public String getNamaItem() {
            return namaItem;
        }

        public String getSubKategori() {
            return subKategori;
        }

        public double getNominal() {
            return nominal;
        }

        public abstract String getKelompokUtama();
    }

    static class TransaksiKeuangan extends PosTransaksi {
        TransaksiKeuangan(String namaItem, String subKategori, double nominal) {
            super(namaItem, subKategori, nominal);
        }

        @Override
        public String getKelompokUtama() {
            return "Manajemen Keuangan";
        }
    }

    static class TransaksiGayaHidup extends PosTransaksi {
        TransaksiGayaHidup(String namaItem, String subKategori, double nominal) {
            super(namaItem, subKategori, nominal);
        }

        @Override
        public String getKelompokUtama() {
            return "Gaya Hidup";
        }
    }

    // HALAMAN / DIALOG LOGIN
    static class DialogLogin extends JDialog {
        private boolean berhasilLogin = false;
        private JTextField txtUsername;
        private JPasswordField txtPassword;

        DialogLogin(Frame parent) {
            super(parent, "Login - Manajemen Keuangan & Gaya Hidup", true);
            setSize(360, 210);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            bangunFormLogin();
        }

        private void bangunFormLogin() {
            JPanel panel = new JPanel(new GridLayout(5, 1, 6, 6));
            panel.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

            JLabel lblHeader = new JLabel("Silakan Login", SwingConstants.CENTER);
            lblHeader.setFont(new Font("SansSerif", Font.BOLD, 15));

            txtUsername = new JTextField();
            txtPassword = new JPasswordField();

            JPanel panelUser = new JPanel(new BorderLayout(8, 0));
            panelUser.add(new JLabel("Username:"), BorderLayout.WEST);
            panelUser.add(txtUsername, BorderLayout.CENTER);

            JPanel panelPass = new JPanel(new BorderLayout(11, 0));
            panelPass.add(new JLabel("Password:"), BorderLayout.WEST);
            panelPass.add(txtPassword, BorderLayout.CENTER);

            JButton btnMasuk = new JButton("Masuk");
            JButton btnBatal = new JButton("Batal");

            JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            panelTombol.add(btnBatal);
            panelTombol.add(btnMasuk);

            panel.add(lblHeader);
            panel.add(panelUser);
            panel.add(panelPass);
            panel.add(new JLabel("Username: deril | Password: 1122", SwingConstants.CENTER));
            panel.add(panelTombol);

            add(panel);

            btnMasuk.addActionListener(e -> prosesLogin());
            txtPassword.addActionListener(e -> prosesLogin());
            btnBatal.addActionListener(e -> dispose());
        }

        private void prosesLogin() {
            String user = txtUsername.getText().trim();
            String pass = new String(txtPassword.getPassword());

            // 2. PENGKONDISIAN
            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Username dan password wajib diisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (user.equalsIgnoreCase(USERNAME_VALID) && pass.equals(PASSWORD_VALID)) {
                berhasilLogin = true;
                JOptionPane.showMessageDialog(this, "Login berhasil! Selamat datang, " + user + ".", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Username atau password salah!", "Gagal Login", JOptionPane.ERROR_MESSAGE);
                txtPassword.setText("");
                txtPassword.requestFocus();
            }
        }

        boolean isBerhasilLogin() {
            return berhasilLogin;
        }
    }

    // 6. STACK DAN QUEUE
    private final Queue<PosTransaksi> antreanTransaksi = new ArrayDeque<>();
    private final Deque<PosTransaksi> riwayatUndo = new ArrayDeque<>();

    // 7. GUI
    private JTextField txtNamaItem;
    private JTextField txtNominal;
    private JComboBox<String> cmbKelompok;
    private JComboBox<String> cmbSubKategori;
    private DefaultTableModel modelTabel;
    private JLabel lblRingkasan;
    private JLabel lblStrukturData;

    private final NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    public Main() {
        setTitle("Manajemen Keuangan & Gaya Hidup");
        setSize(940, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        inisialisasiGUI();
        isiDataAwal();
        perbaruiTampilan();
    }

    private void inisialisasiGUI() {
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel lblJudul = new JLabel("Kategori Manajemen Keuangan & Gaya Hidup", SwingConstants.CENTER);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(lblJudul, BorderLayout.NORTH);

        JPanel panelForm = new JPanel(new GridLayout(8, 1, 6, 4));
        panelForm.setBorder(BorderFactory.createTitledBorder("Form Catatan"));

        txtNamaItem = new JTextField();
        txtNominal = new JTextField();
        cmbKelompok = new JComboBox<>(new String[]{"Manajemen Keuangan", "Gaya Hidup"});
        cmbSubKategori = new JComboBox<>(KATEGORI_KEUANGAN);

        cmbKelompok.addActionListener(e -> {
            cmbSubKategori.removeAllItems();
            String[] sumber = "Manajemen Keuangan".equals(cmbKelompok.getSelectedItem())
                    ? KATEGORI_KEUANGAN
                    : KATEGORI_GAYA_HIDUP;
            for (String item : sumber) {
                cmbSubKategori.addItem(item);
            }
        });

        panelForm.add(new JLabel("Nama Keperluan / Transaksi:"));
        panelForm.add(txtNamaItem);
        panelForm.add(new JLabel("Kelompok Utama:"));
        panelForm.add(cmbKelompok);
        panelForm.add(new JLabel("Sub-Kategori:"));
        panelForm.add(cmbSubKategori);
        panelForm.add(new JLabel("Nominal (Rp):"));
        panelForm.add(txtNominal);

        JButton btnMasukQueue = new JButton("Masukkan ke Antrean (Queue)");
        JButton btnProsesQueue = new JButton("Proses Antrean Terdepan");
        JButton btnUndoStack = new JButton("Undo Terakhir (Stack)");

        JPanel panelTombol = new JPanel(new GridLayout(3, 1, 5, 5));
        panelTombol.add(btnMasukQueue);
        panelTombol.add(btnProsesQueue);
        panelTombol.add(btnUndoStack);

        JPanel panelKiri = new JPanel();
        panelKiri.setLayout(new BoxLayout(panelKiri, BoxLayout.Y_AXIS));
        panelKiri.setPreferredSize(new Dimension(280, 0));
        panelForm.setMaximumSize(new Dimension(Integer.MAX_VALUE, 330));
        panelTombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));

        panelKiri.add(panelForm);
        panelKiri.add(Box.createVerticalStrut(8));
        panelKiri.add(panelTombol);
        add(panelKiri, BorderLayout.WEST);

        String[] kolom = {"No", "Kelompok Utama", "Sub-Kategori", "Nama Keperluan", "Nominal"};
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabel = new JTable(modelTabel);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        JPanel panelBawah = new JPanel(new GridLayout(2, 1, 4, 4));
        panelBawah.setBorder(BorderFactory.createTitledBorder("Evaluasi Keuangan & Gaya Hidup"));

        lblRingkasan = new JLabel();
        lblStrukturData = new JLabel();
        panelBawah.add(lblRingkasan);
        panelBawah.add(lblStrukturData);
        add(panelBawah, BorderLayout.SOUTH);

        btnMasukQueue.addActionListener(e -> tambahKeAntrean());
        btnProsesQueue.addActionListener(e -> prosesSatuAntrean());
        btnUndoStack.addActionListener(e -> undoTransaksiTerakhir());
    }

    // 4. FUNCTION DAN METHOD
    private void isiDataAwal() {
        antreanTransaksi.offer(new TransaksiKeuangan("Dana Darurat", KATEGORI_KEUANGAN[0], 500000));
        antreanTransaksi.offer(new TransaksiKeuangan("Reksadana", KATEGORI_KEUANGAN[1], 300000));
        antreanTransaksi.offer(new TransaksiGayaHidup("Kopi & Makan Siang", KATEGORI_GAYA_HIDUP[0], 180000));
        prosesSatuAntrean();
    }

    private void tambahKeAntrean() {
        String nama = txtNamaItem.getText().trim();
        String nominalBersih = txtNominal.getText().trim().replace(".", "").replace(",", ".");

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama keperluan wajib diisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double nominal;
        try {
            nominal = Double.parseDouble(nominalBersih);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Masukkan nominal angka yang valid.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (nominal <= 0) {
            JOptionPane.showMessageDialog(this, "Nominal harus lebih besar dari 0.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String kelompok = (String) cmbKelompok.getSelectedItem();
        String sub = (String) cmbSubKategori.getSelectedItem();

        PosTransaksi transaksi = "Manajemen Keuangan".equals(kelompok)
                ? new TransaksiKeuangan(nama, sub, nominal)
                : new TransaksiGayaHidup(nama, sub, nominal);

        antreanTransaksi.offer(transaksi);
        txtNamaItem.setText("");
        txtNominal.setText("");
        perbaruiTampilan();
    }

    private void prosesSatuAntrean() {
        PosTransaksi item = antreanTransaksi.poll();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Antrean transaksi kosong.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (item instanceof TransaksiKeuangan) {
            totalKeuangan += item.getNominal();
        } else {
            totalGayaHidup += item.getNominal();
        }

        riwayatUndo.push(item);

        modelTabel.addRow(new Object[]{
                modelTabel.getRowCount() + 1,
                item.getKelompokUtama(),
                item.getSubKategori(),
                item.getNamaItem(),
                formatRupiah.format(item.getNominal())
        });

        perbaruiTampilan();
    }

    private void undoTransaksiTerakhir() {
        PosTransaksi terakhir = riwayatUndo.poll();
        if (terakhir == null) {
            JOptionPane.showMessageDialog(this, "Tidak ada transaksi di Stack untuk di-Undo.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (terakhir instanceof TransaksiKeuangan) {
            totalKeuangan -= terakhir.getNominal();
        } else {
            totalGayaHidup -= terakhir.getNominal();
        }

        if (modelTabel.getRowCount() > 0) {
            modelTabel.removeRow(modelTabel.getRowCount() - 1);

            // 3. PERULANGAN
            for (int i = 0; i < modelTabel.getRowCount(); i++) {
                modelTabel.setValueAt(i + 1, i, 0);
            }
        }

        perbaruiTampilan();
    }

    private String evaluasiPorsi(double keuangan, double gayaHidup) {
        double total = keuangan + gayaHidup;
        if (total <= 0) {
            return "Belum ada data transaksi tercatat.";
        }

        double persenGayaHidup = (gayaHidup / total) * 100.0;
        double persenKeuangan = (keuangan / total) * 100.0;

        if (persenGayaHidup > BATAS_GAYA_HIDUP_PERSEN) {
            return String.format(
                    "Gaya Hidup %.1f%% (melebihi batas %.0f%%) | Keuangan %.1f%% — kurangi pengeluaran gaya hidup.",
                    persenGayaHidup, BATAS_GAYA_HIDUP_PERSEN, persenKeuangan
            );
        } else if (keuangan >= gayaHidup) {
            return String.format(
                    "Sehat: Keuangan %.1f%% lebih dominan dibanding Gaya Hidup %.1f%%.",
                    persenKeuangan, persenGayaHidup
            );
        } else {
            return String.format(
                    "Cukup: Keuangan %.1f%% | Gaya Hidup %.1f%% — jaga keseimbangan.",
                    persenKeuangan, persenGayaHidup
            );
        }
    }

    private void perbaruiTampilan() {
        lblRingkasan.setText(String.format(
                "Keuangan: %s | Gaya Hidup: %s | %s",
                formatRupiah.format(totalKeuangan),
                formatRupiah.format(totalGayaHidup),
                evaluasiPorsi(totalKeuangan, totalGayaHidup)
        ));

        PosTransaksi antreanDepan = antreanTransaksi.peek();
        PosTransaksi undoTeratas = riwayatUndo.peek();

        String infoQueue = (antreanDepan != null)
                ? antreanDepan.getNamaItem() + " (" + formatRupiah.format(antreanDepan.getNominal()) + ")"
                : "Kosong";
        String infoStack = (undoTeratas != null)
                ? undoTeratas.getNamaItem() + " (" + formatRupiah.format(undoTeratas.getNominal()) + ")"
                : "Kosong";

        lblStrukturData.setText(String.format(
                "Queue (FIFO, %d item) — Depan: %s | Stack Undo (LIFO, %d item) — Teratas: %s",
                antreanTransaksi.size(), infoQueue, riwayatUndo.size(), infoStack
        ));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DialogLogin login = new DialogLogin(null);
            login.setVisible(true);

            if (login.isBerhasilLogin()) {
                new Main().setVisible(true);
            } else {
                System.exit(0);
            }
        });
    }
}