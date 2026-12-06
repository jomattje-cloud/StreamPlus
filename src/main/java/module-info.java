module com.example.streamplus {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.streamplus to javafx.fxml;
    exports com.example.streamplus;
}