package br.unicamp.ic.mc322.view;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import br.unicamp.ic.mc322.exception.SaveWriteException;
import br.unicamp.ic.mc322.model.House;
import br.unicamp.ic.mc322.model.lists.CleaningRoutineList;
import br.unicamp.ic.mc322.model.lists.ElementList;
import br.unicamp.ic.mc322.model.lists.ShoppingList;
import br.unicamp.ic.mc322.model.lists.TodoList;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Accordion;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class MainController extends Controller {
    private static final double TASK_PANEL_GAP = 16;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");
    private static final List<String> GREETINGS = List.of("Konnichiwa!", "Oi!", "Hello!", "¡Hola!", "Bonjour!", "Ciao!");
    private static final Random RANDOM = new Random();
    private static String lastGreeting;

    @FXML
    private Accordion accLists;

    @FXML
    private VBox boxBuyingLists;

    @FXML
    private VBox boxNoteLists;

    @FXML
    private VBox boxRecurringLists;

    @FXML
    private VBox boxTaskLists;

    @FXML
    private VBox boxWelcome;

    @FXML
    private Button btnNewList;

    @FXML
    private Button btnSave;

    @FXML
    private Button btnSwitchHouses;

    @FXML
    private Label lblHouseMessage;

    @FXML
    private Label lblLastSave;

    @FXML
    private Label lblWelcome;

    @FXML
    private StackPane paneCenter;

    @FXML
    private StackPane paneLeft;

    @FXML
    private TitledPane paneBuyingLists;

    @FXML
    private TitledPane paneNoteLists;

    @FXML
    private TitledPane paneRecurringLists;

    @FXML
    private TitledPane paneTaskLists;

    @FXML
    private SplitPane splitPaneMain;

    @FXML
    private TextField txtHouseTitle;

    private House house;
    private ElementList<?> openList;
    private ListController listPanel;
    private Parent taskPanel;
    private double sidebarWidth;

    @FXML
    private void initialize() {
        greet();
        txtHouseTitle.textProperty().addListener((obs, old, text) -> hideMessage(lblHouseMessage));
        // Clicar fora do campo também confirma o nome novo
        txtHouseTitle.focusedProperty().addListener((obs, was, focused) -> {
            if (!focused && house != null)
                renameHouse();
        });
        paneCenter.widthProperty().addListener((obs, old, width) -> placeTaskPanel());
        splitPaneMain.addEventFilter(MouseEvent.MOUSE_RELEASED, e -> {
            if (isDivider(e.getTarget()))
                sidebarWidth = paneLeft.getWidth();
        });
        splitPaneMain.widthProperty().addListener((obs, old, width) -> Platform.runLater(this::restoreSidebar));
    }

    void setHouse(House house) {
        this.house = house;
        txtHouseTitle.setText(house.getName());
        refresh();
        house.getLists().stream().findFirst().ifPresent(l -> accLists.setExpandedPane(paneOf(l)));
        updateLastSave();

        paneCenter.getScene().getAccelerators().put(
                new KeyCodeCombination(KeyCode.S, KeyCombination.SHORTCUT_DOWN), this::save);
        // Sem isso o campo do nome abre focado e com o texto todo selecionado
        paneCenter.requestFocus();
    }

    void refresh() {
        for (VBox box : new VBox[] { boxRecurringLists, boxTaskLists, boxBuyingLists, boxNoteLists })
            box.getChildren().clear();

        for (ElementList<?> list : house.getLists())
            boxOf(list).getChildren().add(listItem(list));

        for (VBox box : new VBox[] { boxRecurringLists, boxTaskLists, boxBuyingLists, boxNoteLists }) {
            if (box.getChildren().isEmpty()) {
                Label empty = new Label("Nenhuma lista");
                empty.getStyleClass().add("font-caption");
                box.getChildren().add(empty);
            }
        }
    }

    void openList(ElementList<?> list) {
        ListController controller = window.load("list_panel.fxml");
        controller.setMain(this);
        controller.setList(list);
        paneCenter.getChildren().setAll(controller.getRoot());
        listPanel = controller;
        taskPanel = null;

        openList = list;
        accLists.setExpandedPane(paneOf(list));
        refresh();
        paneCenter.requestFocus();
    }

    void closeList() {
        greet();
        paneCenter.getChildren().setAll(boxWelcome);
        listPanel = null;
        taskPanel = null;
        openList = null;
        refresh();
        paneCenter.requestFocus();
    }

    private void greet() {
        List<String> options = new ArrayList<>(GREETINGS);
        options.remove(lastGreeting);
        lastGreeting = options.get(RANDOM.nextInt(options.size()));
        lblWelcome.setText(lastGreeting);
    }

    void showTaskPanel(Parent panel) {
        closeTaskPanel();
        StackPane.setAlignment(panel, Pos.CENTER_RIGHT);
        paneCenter.getChildren().add(panel);
        taskPanel = panel;
        placeTaskPanel();
    }

    void closeTaskPanel() {
        paneCenter.getChildren().remove(taskPanel);
        taskPanel = null;
        placeTaskPanel();
        paneCenter.requestFocus();
    }

    /* Com espaço, a lista encolhe e o painel do item fica ao lado.
     sem espaço, o painel fica por cima da lista */
    private void placeTaskPanel() {
        if (listPanel == null)
            return;
        double side = taskPanel == null ? 0 : taskPanel.prefWidth(-1) + TASK_PANEL_GAP;
        boolean fits = side > 0 && paneCenter.getWidth() - side >= listPanel.neededWidth();
        StackPane.setMargin(listPanel.getRoot(), fits ? new Insets(0, side, 0, 0) : Insets.EMPTY);
    }

    private void restoreSidebar() {
        if (sidebarWidth == 0)
            sidebarWidth = paneLeft.getWidth();
        double missing = Math.min(sidebarWidth - paneLeft.getWidth(), paneCenter.getWidth() - paneCenter.getMinWidth());
        if (missing <= 0)
            return;
        Insets insets = splitPaneMain.getInsets();
        double width = splitPaneMain.getWidth() - insets.getLeft() - insets.getRight();
        SplitPane.Divider divider = splitPaneMain.getDividers().get(0);
        divider.setPosition(divider.getPosition() + missing / width);
    }

    private static boolean isDivider(Object target) {
        for (Node n = target instanceof Node node ? node : null; n != null; n = n.getParent()) {
            if (n.getStyleClass().contains("split-pane-divider"))
                return true;
        }
        return false;
    }

    @FXML
    void onBtnNewListClick(ActionEvent event) {
        NewListModalController modal = window.load("new_list_modal.fxml");
        window.showModal(modal, "Nova lista");
        modal.getCreated().ifPresent(this::openList);
    }

    @FXML
    void onBtnSaveClick(ActionEvent event) {
        save();
    }

    @FXML
    void onBtnSwitchHousesClick(ActionEvent event) {
        window.leaveHouse();
    }

    @FXML
    void onTxtHouseTitleUpdate(ActionEvent event) {
        renameHouse();
        paneCenter.requestFocus();
    }

    private void renameHouse() {
        String name = txtHouseTitle.getText().strip();
        if (name.equals(house.getName())) {
            txtHouseTitle.setText(name);
            return;
        }
        try {
            house.setName(name);
            txtHouseTitle.setText(name);
        } catch (IllegalArgumentException e) {
            txtHouseTitle.setText(house.getName());
            showMessage(lblHouseMessage, e.getMessage());
        }
    }

    private void save() {
        renameHouse();
        try {
            window.saveHouse();
        } catch (SaveWriteException e) {
            window.showError("Não foi possível salvar a casa", e.getMessage());
        }
        updateLastSave();
    }

    private void updateLastSave() {
        window.getPersistence().lastSaveDate().ifPresentOrElse(
                date -> lblLastSave.setText("Salvo em " + date.format(DATE_FORMAT)),
                () -> lblLastSave.setText("Ainda não salva"));
    }

    private HBox listItem(ElementList<?> list) {
        Label title = new Label(list.getTitle());
        Label count = new Label(countText(list.getElements().size()));
        count.getStyleClass().add("font-caption");
        count.setMinWidth(Region.USE_PREF_SIZE);

        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox item = new HBox(8, title, gap, count);
        item.getStyleClass().add(list == openList ? "nav-item-active" : "nav-item");
        if (list instanceof TodoList<?> todo && todo.isCompleted()) {
            item.getStyleClass().add("nav-item-completed");
        }
        item.setOnMouseClicked(e -> openList(list));
        return item;
    }

    private static String countText(int n) {
        return switch (n) {
            case 0 -> "vazia";
            case 1 -> "1 item";
            default -> n + " itens";
        };
    }

    private VBox boxOf(ElementList<?> list) {
        if (list instanceof CleaningRoutineList) {
            return boxRecurringLists;
        } else if (list instanceof ShoppingList) {
            return boxBuyingLists;
        } else if (list instanceof TodoList<?>) {
            return boxTaskLists;
        }
        return boxNoteLists;
    }

    private TitledPane paneOf(ElementList<?> list) {
        VBox box = boxOf(list);
        if (box == boxRecurringLists)
            return paneRecurringLists;
        else if (box == boxBuyingLists)
            return paneBuyingLists;
        else if (box == boxTaskLists)
            return paneTaskLists;

        return paneNoteLists;
    }
}
