package application;

import javafx.scene.control.TextField;

/**
 * TextField kustom yang hanya menerima angka (digit).
 */
public class NumberField extends TextField {

    public NumberField() {
        this.textProperty().addListener((obs, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                setText(newValue.replaceAll("[^\\d]", ""));
            }
        });
    }

    public int getIntValue() {
        try {
            return Integer.parseInt(getText());
        } catch (NumberFormatException e) {
            return 0; // Kembalikan 0 jika kosong atau tidak valid
        }
    }
}