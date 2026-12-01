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
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.text.Font;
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
        stage.setResizable(false);
        stage.setOnCloseRequest(e -> {
            if (house != null && !saveOrConfirmLeaving()) {
                e.consume();
            }
        });
        showStart();
        stage.show();
    }

    public void showStart() {
        show("start_view.fxml");
    }

    public void showCreateHouse() {
        show("create_house_view.fxml");
    }

    public void createHouse(House h) {
        persistence.save(h);
        openHouse(h);
    }

    public void loadHouse() {
        openHouse(persistence.load());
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
        MainController controller = show("main_view.fxml");
        controller.setHouse(h);
    }

    private boolean saveOrConfirmLeaving() {
        try {
            persistence.save(house);
            return true;
        } catch (SaveWriteException e) {
            ButtonType leave = new ButtonType("Sair sem salvar", ButtonBar.ButtonData.OK_DONE);
            ButtonType stay = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
            Alert alert = new Alert(Alert.AlertType.WARNING, e.getMessage(), leave, stay);
            alert.initOwner(stage);
            alert.setTitle("Batuta");
            alert.setHeaderText("Não foi possível salvar a casa");
            Optional<ButtonType> answer = alert.showAndWait();
            return answer.isPresent() && answer.get() == leave;
        }
    }

    private <C extends Controller> C show(String fxml) {
        FXMLLoader loader = new FXMLLoader(MainWindow.class.getResource(VIEW_PATH + fxml));
        Parent root;
        try {
            root = loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível abrir a tela " + fxml, e);
        }
        C controller = loader.getController();
        controller.setWindow(this);

        stage.setScene(new Scene(root));
        stage.sizeToScene();
        stage.centerOnScreen();
        return controller;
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
