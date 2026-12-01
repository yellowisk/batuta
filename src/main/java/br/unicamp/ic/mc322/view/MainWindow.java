package br.unicamp.ic.mc322.view;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Optional;

import br.unicamp.ic.mc322.exception.SaveWriteException;
import br.unicamp.ic.mc322.model.House;
import br.unicamp.ic.mc322.persistence.HousePersistence;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class MainWindow extends Application {
    private static final String VIEW_PATH = "/br/unicamp/ic/mc322/view/";
    private static final String[] FONTS = {
            "BryndanWrite-Regular.ttf",
            "Nunito-Regular.ttf",
            "Nunito-Light.ttf",
            "Nunito-Medium.ttf",
            "Nunito-Bold.ttf"
    };

    private final HousePersistence persistence = new HousePersistence();
    private Stage stage;
    private House house;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        loadFonts();

        stage.setTitle("Batuta");
        stage.setOnCloseRequest(e -> {
            if (house != null && !saveOrConfirmLeaving()) {
                e.consume();
            }
        });
        showStart();
        stage.show();
    }

    public void showStart() {
        show("start_view.fxml", false);
    }

    public void showCreateHouse() {
        show("create_house_view.fxml", false);
    }

    public void createHouse(House h) {
        persistence.save(h);
        openHouse(h);
    }

    public void loadHouse() {
        openHouse(persistence.load());
    }

    public void saveHouse() {
        persistence.save(house);
    }

    public void leaveHouse() {
        if (saveOrConfirmLeaving()) {
            house = null;
            showStart();
        }
    }

    public void exit() {
        if (house == null || saveOrConfirmLeaving()) {
            Platform.exit();
        }
    }

    public House getHouse() {
        return house;
    }

    public HousePersistence getPersistence() {
        return persistence;
    }

    private void openHouse(House h) {
        house = h;
        MainController controller = show("main_view.fxml", true);
        controller.setHouse(h);
    }

    private boolean saveOrConfirmLeaving() {
        try {
            saveHouse();
            return true;
        } catch (SaveWriteException e) {
            return confirm("Não foi possível salvar a casa", e.getMessage(), "Sair sem salvar", "Cancelar");
        }
    }

    public boolean confirm(String header, String text, String confirmLabel, String cancelLabel) {
        ButtonType yes = new ButtonType(confirmLabel, ButtonBar.ButtonData.OK_DONE);
        ButtonType no = new ButtonType(cancelLabel, ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alert = new Alert(Alert.AlertType.WARNING, text, yes, no);
        Optional<ButtonType> answer = showAlert(alert, header);
        return answer.isPresent() && answer.get() == yes;
    }

    public void showError(String header, String text) {
        showAlert(new Alert(Alert.AlertType.ERROR, text), header);
    }

    private Optional<ButtonType> showAlert(Alert alert, String header) {
        alert.initOwner(stage);
        alert.setTitle("Batuta");
        alert.setHeaderText(header);
        return alert.showAndWait();
    }

    private <C extends Controller> C show(String fxml, boolean resizable) {
        C controller = load(fxml);
        Parent root = controller.getRoot();
        stage.setScene(new Scene(root));
        // As telas iniciais têm tamanho fixo; volta ao normal se a principal estava maximizada
        if (!resizable)
            stage.setMaximized(false);
        stage.setResizable(resizable);
        stage.sizeToScene();

        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        stage.setMinWidth(resizable ? Math.min(root.minWidth(-1), screen.getWidth()) : 0);
        stage.setMinHeight(resizable ? Math.min(root.minHeight(-1), screen.getHeight()) : 0);
        // Antes do primeiro show() o stage.getWidth() é NaN
        if (root.prefWidth(-1) > screen.getWidth() || root.prefHeight(-1) > screen.getHeight()) {
            stage.setWidth(Math.min(root.prefWidth(-1), screen.getWidth()));
            stage.setHeight(Math.min(root.prefHeight(-1), screen.getHeight()));
        }
        stage.centerOnScreen();
        return controller;
    }

    // Carrega a tela sem exibir... painéis dentro de outra tela também passam por aqui
    public <C extends Controller> C load(String fxml) {
        FXMLLoader loader = new FXMLLoader(MainWindow.class.getResource(VIEW_PATH + fxml));
        Parent root;
        try {
            root = loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível abrir a tela " + fxml, e);
        }
        C controller = loader.getController();
        controller.init(this, root);
        return controller;
    }

    void showModal(Controller controller, String title) {
        Stage modal = new Stage();
        modal.initOwner(stage);
        modal.initModality(Modality.WINDOW_MODAL);
        modal.setTitle(title);
        modal.setResizable(false);
        Scene scene = new Scene(controller.getRoot());
        scene.getAccelerators().put(new KeyCodeCombination(KeyCode.ESCAPE), modal::hide);
        modal.setScene(scene);
        modal.showAndWait();
    }

    private void loadFonts() {
        for (String font : FONTS) {
            try (InputStream stream = MainWindow.class.getResourceAsStream(VIEW_PATH + "fonts/" + font)) {
                if (stream != null) {
                    Font.loadFont(stream, 14);
                }
            } catch (IOException ignored) {
                // Sem a fonte, o JavaFX usa a padrão do sistema
            }
        }
    }
}
