module com.spa.monkeytyper {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.spa.monkeytyper to javafx.fxml;
    opens com.spa.monkeytyper.controller to javafx.fxml;
    exports com.spa.monkeytyper;
}