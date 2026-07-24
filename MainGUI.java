import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * View & Controller Layer
 * Aplikasi Database Buronan (Bounty Target) - Nusantara Cyber Intelligence Agency.
 *
 * Berisi:
 * - Input Nama Target & Harga Bounty
 * - Tombol "Tambahkan" (Lambda Listener)
 * - JTable (dibungkus JScrollPane) untuk menampilkan data dari MySQL
 */
public class MainGUI extends JFrame {

    private JTextField txtNama;
    private JTextField txtBounty;
    private JButton btnTambah;
    private JTable tabelTarget;
    private DefaultTableModel modelTabel;

    private final TargetDAO targetDAO = new TargetDAO();

    public MainGUI() {
        setTitle("Nusantara Cyber - Database Buronan (Bounty Target)");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        inisialisasiPanelInput();
        inisialisasiTabel();

        // Muat data pertama kali saat aplikasi dibuka
        refreshTabel();
    }

    // ================= Panel Input (Nama, Bounty, Tombol Tambah) =================
    private void inisialisasiPanelInput() {
        JPanel panelInput = new JPanel(new GridBagLayout());
        panelInput.setBorder(BorderFactory.createTitledBorder("Input Data Target"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Label & Field Nama
        gbc.gridx = 0; gbc.gridy = 0;
        panelInput.add(new JLabel("Nama Target:"), gbc);

        txtNama = new JTextField(20);
        gbc.gridx = 1; gbc.gridy = 0;
        panelInput.add(txtNama, gbc);

        // Label & Field Bounty
        gbc.gridx = 0; gbc.gridy = 1;
        panelInput.add(new JLabel("Harga Bounty:"), gbc);

        txtBounty = new JTextField(20);
        gbc.gridx = 1; gbc.gridy = 1;
        panelInput.add(txtBounty, gbc);

        // Tombol Tambahkan
        btnTambah = new JButton("Tambahkan");
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        panelInput.add(btnTambah, gbc);

        // [UAS] - Bukti Pemahaman
        // Lambda Listener untuk tombol "Tambahkan"
        btnTambah.addActionListener(e -> aksiTambahData());

        add(panelInput, BorderLayout.NORTH);
    }

    // ================= Tabel (JTable dibungkus JScrollPane) =================
    private void inisialisasiTabel() {
        String[] kolom = {"ID", "Nama Target", "Harga Bounty"};
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Tabel hanya untuk menampilkan data, tidak untuk diedit langsung
            }
        };

        tabelTarget = new JTable(modelTabel);
        JScrollPane scrollPane = new JScrollPane(tabelTarget);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Daftar Buronan (Bounty Target)"));

        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Aksi yang dijalankan saat tombol "Tambahkan" ditekan.
     * Melakukan validasi input, exception handling parsing angka,
     * simpan ke database via DAO, lalu refresh JTable.
     */
    private void aksiTambahData() {
        String nama = txtNama.getText().trim();
        String bountyText = txtBounty.getText().trim();

        if (nama.isEmpty() || bountyText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Nama Target dan Harga Bounty tidak boleh kosong!",
                    "Input Tidak Lengkap",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int hargaBounty;
        try {
            // [UAS] - Bukti Pemahaman
            // Parsing teks ke Integer dibungkus try-catch untuk menangani NumberFormatException
            hargaBounty = Integer.parseInt(bountyText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Harga Bounty harus berupa angka! Anda menginput: \"" + bountyText + "\"",
                    "Format Angka Salah",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Target targetBaru = new Target(nama, hargaBounty);
        boolean berhasil = targetDAO.simpanTarget(targetBaru);

        if (berhasil) {
            txtNama.setText("");
            txtBounty.setText("");
            refreshTabel();
            JOptionPane.showMessageDialog(this,
                    "Data target berhasil ditambahkan ke database.",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan data ke database. Periksa koneksi MySQL.",
                    "Error Database",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Membersihkan isi JTable lalu mengisinya kembali
     * dengan data terbaru hasil query dari MySQL.
     */
    private void refreshTabel() {
        // [UAS] - Bukti Pemahaman
        // Bersihkan seluruh baris tabel sebelum diisi ulang agar tidak terjadi duplikasi data
        modelTabel.setRowCount(0);

        List<Target> daftarTarget = targetDAO.ambilSemuaTarget();
        for (Target t : daftarTarget) {
            modelTabel.addRow(new Object[]{
                    t.getId(),
                    t.getNamaTarget(),
                    t.getHargaBounty()
            });
        }
    }

    public static void main(String[] args) {
        // Jalankan GUI di Event Dispatch Thread (praktik standar Swing)
        SwingUtilities.invokeLater(() -> {
            MainGUI frame = new MainGUI();
            frame.setVisible(true);
        });
    }
}