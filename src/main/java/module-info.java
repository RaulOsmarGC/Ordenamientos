module com.clase.ordenamiento {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.clase.ordenamiento to javafx.fxml;
    exports com.clase.ordenamiento;
}