package application;

import javafx.scene.control.TextField;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Locale;

/**
 * TextField kustom yang hanya menerima angka dan secara otomatis 
 * memformat angka dengan pemisah ribuan (titik) saat diketik (Locale Indonesia).
 */
public class CurrencyField extends TextField {

    private final NumberFormat format;
    private double value = 0;

    public CurrencyField() {
        // Locale Indonesia (id, ID) menggunakan titik sebagai pemisah ribuan
        this.format = NumberFormat.getNumberInstance(new Locale("id", "ID"));
        this.format.setMaximumFractionDigits(0); // Tidak ada angka desimal
        this.format.setGroupingUsed(true); // Aktifkan pemisah ribuan

        // Listener untuk memproses input
        this.textProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) {
                value = 0;
                return;
            }
            
            // Hapus semua karakter non-digit untuk mendapatkan nilai mentah
            String cleanText = newValue.replaceAll("[^\\d]", "");
            
            if (!cleanText.isEmpty()) {
                try {
                    // Coba parse nilai mentah (tanpa titik)
                    value = format.parse(cleanText).doubleValue();
                    
                    // Format ulang nilai untuk ditampilkan (dengan titik)
                    String formattedText = format.format(value);
                    
                    // Hindari loop tak terbatas: hanya set teks jika berbeda
                    if (!formattedText.equals(newValue)) {
                        setText(formattedText);
                        // Pertahankan kursor di akhir
                        positionCaret(formattedText.length());
                    }
                    
                } catch (ParseException e) {
                    // Jika gagal parse, kembalikan ke nilai lama atau kosongkan
                    setText(oldValue);
                    value = 0; // Atau biarkan nilai lama jika Anda memilih untuk itu
                }
            } else {
                 value = 0;
            }
        });
        
        // Membatasi input agar hanya menerima digit (opsional)
        this.addEventFilter(javafx.scene.input.KeyEvent.KEY_TYPED, event -> {
            if (!event.getCharacter().matches("[0-9]")) {
                // Biarkan Backspace dan Delete
                if (event.getCharacter().matches("[\\u0008\\u007F]")) {
                    return;
                }
                event.consume();
            }
        });
    }

    /**
     * Mengambil nilai harga yang sebenarnya (double) tanpa pemisah ribuan.
     */
    public double getDoubleValue() {
        return this.value;
    }
}