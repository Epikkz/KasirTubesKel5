package application;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.application.Application;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.text.NumberFormat;
import java.util.Locale;

public class Main extends Application {

    private TableView<Barang> tabel;
    private ObservableList<Barang> dataBarang;

    private TextField namaField;
    private CurrencyField hargaField; 
    private NumberField jumlahField;  
    
    private TextField namaPelangganField;
    private ComboBox<String> memberCombo;

    private Label subtotalLabel, diskonLabel, pajakLabel, totalLabel;

    private double subtotal = 0;
    private double diskon = 0;
    private double pajak = 0;
    private double total = 0;
    private boolean isMember = false;

    private final NumberFormat currencyFormat = NumberFormat.getNumberInstance(new Locale("id", "ID"));
    

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Aplikasi Kasir Toko - JavaFX");
        primaryStage.getIcons().add(
        	    new javafx.scene.image.Image(getClass().getResourceAsStream("icons.png"))
        	);
        
        Image PlusImg = new Image(getClass().getResourceAsStream("plus.png"));
        Image exitImg = new Image(getClass().getResourceAsStream("exit.png"));
        Image printImg = new Image(getClass().getResourceAsStream("print.png"));

        // --- TABEL BARANG ---
        tabel = new TableView<>();
        dataBarang = FXCollections.observableArrayList();
        tabel.setItems(dataBarang);
        // Tambah ID untuk styling
        tabel.setId("barang-tabel"); 

        // ... (Definisi TableColumn dan CellFactory yang sudah diformat) ...
        
        TableColumn<Barang, String> namaCol = new TableColumn<>("Nama Barang");
        namaCol.setCellValueFactory(new PropertyValueFactory<>("nama"));

        TableColumn<Barang, Double> hargaCol = new TableColumn<>("Harga");
        hargaCol.setCellValueFactory(new PropertyValueFactory<>("harga"));
        hargaCol.setCellFactory(column -> new TableCell<Barang, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(currencyFormat.format(item));
                }
            }
        });

        TableColumn<Barang, Integer> jumlahCol = new TableColumn<>("Jumlah");
        jumlahCol.setCellValueFactory(new PropertyValueFactory<>("jumlah"));

        TableColumn<Barang, Double> subCol = new TableColumn<>("Subtotal");
        subCol.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        subCol.setCellFactory(column -> new TableCell<Barang, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(currencyFormat.format(item));
                }
            }
        });

        tabel.getColumns().addAll(namaCol, hargaCol, jumlahCol, subCol);
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);


        // --- INPUT BARANG ---
        namaField = new TextField();
        namaField.setPromptText("Nama Barang");

        // INSTANSIASI BARU
        hargaField = new CurrencyField(); 
        hargaField.setPromptText("Harga");

        // INSTANSIASI BARU
        jumlahField = new NumberField(); 
        jumlahField.setPromptText("Jumlah");


        Button tambahBtn = new Button("");
        tambahBtn.setOnAction(e -> tambahBarang());
        tambahBtn.setGraphic(new ImageView(PlusImg));

        HBox inputBox = new HBox(10, namaField, hargaField, jumlahField, tambahBtn);
        inputBox.setAlignment(Pos.CENTER_LEFT); // Ubah ke LEFT untuk tampilan lebih rapi


        // --- KOLOM PELANGGAN ---
        Label pelangganLabel = new Label("Pelanggan:");
        namaPelangganField = new TextField();
        namaPelangganField.setPromptText("Nama Pelanggan");

        Label memberLabel = new Label("Status:");
        memberCombo = new ComboBox<>();
        memberCombo.getItems().addAll("Non-Member", "Member");
        memberCombo.setValue("Non-Member");
        // Listener ComboBox untuk diskon otomatis
        memberCombo.setOnAction(e -> {
            isMember = memberCombo.getValue().equals("Member");
            hitungTotal(); // Panggil hitungTotal untuk menerapkan diskon member
        });

        VBox pelangganBox = new VBox(10, pelangganLabel, namaPelangganField, memberLabel, memberCombo);
        pelangganBox.setPadding(new Insets(10));
        pelangganBox.setAlignment(Pos.TOP_LEFT);
        pelangganBox.setPrefWidth(250);
        pelangganBox.setMinHeight(300);
        // Tambah ID untuk styling sidebar
        pelangganBox.setId("pelanggan-box");


        // --- LABEL TOTAL ---
        subtotalLabel = new Label("Subtotal: Rp 0");
        diskonLabel = new Label("Diskon: Rp 0");
        pajakLabel = new Label("Pajak: Rp 0");
        totalLabel = new Label("Total: Rp 0");
        // Tambahkan style untuk label total agar lebih menonjol
        totalLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #D32F2F;"); // Merah tua

        VBox totalBox = new VBox(8, subtotalLabel, diskonLabel, pajakLabel, totalLabel);
        totalBox.setPadding(new Insets(15));
        // Ganti style inline lama dengan style baru yang lebih modern
        totalBox.setStyle("-fx-background-color: #FFFDE7; -fx-border-color: #FFC107; -fx-border-width: 2px; -fx-border-radius: 5px; -fx-background-radius: 5px;");


        // --- TOMBOL BAWAH ---
        Button fakturBaruBtn = new Button("Faktur Baru");
        fakturBaruBtn.setOnAction(e -> bersihkanData());
        fakturBaruBtn.setGraphic(new ImageView(PlusImg));

        Button printBtn = new Button("Print");
        printBtn.setOnAction(e -> {
            StrukPrinter.tampilkanStruk(primaryStage,
					namaPelangganField.getText(),
					isMember,
					diskon,
					pajak,
					total,
					dataBarang);
        });
        printBtn.setGraphic(new ImageView(printImg));

        Button keluarBtn = new Button("❌ Keluar");
        keluarBtn.setOnAction(e -> primaryStage.close());
        keluarBtn.setGraphic(new ImageView(exitImg));
        // Tambah ID untuk styling tombol keluar
        keluarBtn.setId("keluar-btn");

        HBox tombolBox = new HBox(20, fakturBaruBtn, printBtn, keluarBtn);
        tombolBox.setAlignment(Pos.CENTER);
        tombolBox.setPadding(new Insets(10));

        VBox kiri = new VBox(10, inputBox, tabel, totalBox, tombolBox);
        kiri.setPadding(new Insets(10));
        kiri.setAlignment(Pos.TOP_CENTER);

        HBox root = new HBox(15, kiri, pelangganBox);
        root.setPadding(new Insets(15));
        
        root.getStyleClass().add("root-pane");

        Scene scene = new Scene(root, 900, 600);
        
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // ... (METHOD TAMBAH BARANG, HITUNG TOTAL, dan BERSIHKAN DATA sama seperti sebelumnya) ...
    // --- METHOD TAMBAH BARANG ---
    private void tambahBarang() {
        try {
            String nama = namaField.getText();
            // Ambil nilai mentah (double) dari CurrencyField
            double harga = hargaField.getDoubleValue(); 
            // Ambil nilai mentah (int) dari NumberField
            int jumlah = jumlahField.getIntValue(); 

            // Cek jika ada input yang kosong/nol
            if (nama.isEmpty() || harga <= 0 || jumlah <= 0) {
                 new Alert(Alert.AlertType.ERROR, "Semua kolom harus diisi dengan nilai yang valid!").show();
                 return;
            }

            Barang b = new Barang(nama, harga, jumlah);
            dataBarang.add(b);

            hitungTotal();

            // Kosongkan input
            namaField.clear();
            hargaField.clear();
            jumlahField.clear();

        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Input tidak valid! Periksa Harga/Jumlah.").show();
        }
    }

    // --- FUNCTION HITUNG TOTAL ---
    private void hitungTotal() {
        subtotal = 0;
        for (Barang b : dataBarang) {
            subtotal += b.getSubtotal();
        }

        if (subtotal > 1_000_000) {
            diskon = subtotal * 0.3; // 30%
        } else if (subtotal > 500_000) {
            diskon = subtotal * 0.2; // 20%
        } else {
            diskon = 0;
        }

        // 2. Tambahkan diskon member +5% (ke total diskon)
        if (isMember) {
            // Tambahkan diskon sebesar 5% dari subtotal ke diskon yang sudah ada
            diskon += subtotal * 0.05; 
        }

        pajak = (subtotal - diskon) * 0.1; // 10% pajak
        total = subtotal - diskon + pajak;

        // Menggunakan NumberFormat untuk menampilkan angka dengan pemisah ribuan titik
        subtotalLabel.setText("Subtotal: Rp " + currencyFormat.format(subtotal));
        diskonLabel.setText("Diskon: Rp " + currencyFormat.format(diskon));
        pajakLabel.setText("Pajak: Rp " + currencyFormat.format(pajak));
        totalLabel.setText("Total: Rp " + currencyFormat.format(total));
    }

    // --- FUNCTION BERSIHKAN DATA ---
    private void bersihkanData() {
        dataBarang.clear();
        subtotal = 0;
        diskon = 0;
        pajak = 0;
        total = 0;
        subtotalLabel.setText("Subtotal: Rp 0");
        diskonLabel.setText("Diskon: Rp 0");
        pajakLabel.setText("Pajak: Rp 0");
        totalLabel.setText("Total: Rp 0");
        namaPelangganField.clear();
        memberCombo.setValue("Non-Member");
        isMember = false;
    }

    public static void main(String[] args) {
        launch(args);
    }
}