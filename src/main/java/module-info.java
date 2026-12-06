module com.example.steamplus {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.steamplus to javafx.fxml;
    exports com.example.steamplus;
}