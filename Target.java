/**
 * Entity Class: Target
 * Merepresentasikan satu baris data pada tabel bounty_list.
 * Menerapkan konsep Enkapsulasi (M12):
 * - Seluruh field bersifat private
 * - Akses hanya melalui getter dan setter
 */
public class Target {

    // Enkapsulasi: field private, tidak bisa diakses langsung dari luar class
    private int id;
    private String namaTarget;
    private int hargaBounty;

    // Constructor kosong (dibutuhkan saat data belum punya id, misalnya sebelum insert)
    public Target() {
    }

    // Constructor tanpa id (dipakai saat akan menyimpan data baru ke database)
    public Target(String namaTarget, int hargaBounty) {
        this.namaTarget = namaTarget;
        this.hargaBounty = hargaBounty;
    }

    // Constructor lengkap (dipakai saat membaca data dari database, sudah ada id)
    public Target(int id, String namaTarget, int hargaBounty) {
        this.id = id;
        this.namaTarget = namaTarget;
        this.hargaBounty = hargaBounty;
    }

    // ================= Getter & Setter (Enkapsulasi) =================

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNamaTarget() {
        return namaTarget;
    }

    public void setNamaTarget(String namaTarget) {
        this.namaTarget = namaTarget;
    }

    public int getHargaBounty() {
        return hargaBounty;
    }

    public void setHargaBounty(int hargaBounty) {
        this.hargaBounty = hargaBounty;
    }

    @Override
    public String toString() {
        return "Target{" +
                "id=" + id +
                ", namaTarget='" + namaTarget + '\'' +
                ", hargaBounty=" + hargaBounty +
                '}';
    }
}