import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class SecurityLogger {

    // Bukti Pemahaman
    // Instance dibuat sekali saja saat class pertama kali dimuat (thread-safe by JVM)
    private static final SecurityLogger instance = new SecurityLogger();

    // Media penyimpanan log sementara (in-memory)
    private final List<String> logAksi;

    private final SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    // Bukti Pemahaman
    // Constructor bersifat PRIVATE -> kunci utama Singleton Pattern.
    // Mencegah class lain melakukan "new SecurityLogger()" dari luar.
    private SecurityLogger() {
        logAksi = new ArrayList<>();
    }

    /**
     * Titik akses tunggal (global point of access) untuk mendapatkan
     * instance SecurityLogger yang sama di manapun dipanggil.
     */
    public static SecurityLogger getInstance() {
        return instance;
    }

    /**
     * Mencatat sebuah aksi ke dalam log.
     * Method ini "synchronized" agar aman diakses oleh banyak thread
     * secara bersamaan (kebal Race Condition) - misalnya jika beberapa
     * proses simpan data terjadi hampir bersamaan.
     */
    public synchronized void catatLog(String aksi) {
        String waktu = formatter.format(new Date());
        String entry = "[" + waktu + "] " + aksi;
        logAksi.add(entry);
        System.out.println("SECURITY LOG >> " + entry);
    }

    /**
     * Mengambil salinan seluruh log yang sudah tercatat.
     * Dikembalikan sebagai list baru agar list internal tidak
     * bisa dimodifikasi langsung dari luar (defensive copy).
     */
    public synchronized List<String> getSemuaLog() {
        return new ArrayList<>(logAksi);
    }
}