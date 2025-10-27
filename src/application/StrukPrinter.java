package application;

import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;

public class StrukPrinter {

    public static void tampilkanStruk(Stage parentStage, String namaPelanggan, boolean isMember,
                                      double totalDiskon, double totalPajak, double totalAkhir,
                                      java.util.List<Barang> dataBarang) {

        // 🔒 Validasi data
        if (dataBarang == null || dataBarang.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Belum ada barang untuk dicetak!").show();
            return;
        }

        // 🧾 Bangun teks struk
        StringBuilder sb = new StringBuilder();
        sb.append("===== STRUK BELANJA =====\n");
        sb.append("Pelanggan: ").append(namaPelanggan.isEmpty() ? "-" : namaPelanggan).append("\n");
        sb.append(isMember ? "Status: MEMBER\n\n" : "Status: NON-MEMBER\n\n");

        for (Barang b : dataBarang) {
        	sb.append(String.format("%-15s %5.0f x %5d = %10.2f\n",
        		    b.getNama(), b.getHarga(), b.getJumlah(), b.getSubtotal()));

        }

        sb.append("\n-----------------------------\n");
        sb.append(String.format("Diskon : Rp %,d\n", (int) totalDiskon));
        sb.append(String.format("Pajak  : Rp %,d\n", (int) totalPajak));
        sb.append(String.format("Total  : Rp %,d\n", (int) totalAkhir));
        sb.append("=============================\n");
        sb.append("Terima kasih telah berbelanja!\n");

        // 📜 Buat tampilan struk
        TextArea area = new TextArea(sb.toString());
        area.setFont(Font.font("Consolas", 14));
        area.setEditable(false);

        Button printNow = new Button("🖨️ Print Sekarang");
        printNow.setOnAction(e -> {
            PrinterJob job = PrinterJob.createPrinterJob();
            if (job != null && job.showPrintDialog(parentStage)) {
                boolean success = job.printPage(area);
                if (success) {
                    job.endJob();
                    new Alert(Alert.AlertType.INFORMATION, "Struk berhasil dicetak!").show();
                } else {
                    new Alert(Alert.AlertType.ERROR, "Gagal mencetak struk!").show();
                }
            }
        });

        VBox vbox = new VBox(10, area, printNow);
        vbox.setPadding(new Insets(15));

        Stage printStage = new Stage();
        printStage.setTitle("🧾 Struk Belanja");
        printStage.setScene(new Scene(vbox, 400, 500));
        printStage.show();
    }


}
