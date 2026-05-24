package fr.alessdevita.devlibfx.panel;

import fr.alessdevita.devlibfx.IFxApplication;
import javafx.scene.Scene;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class PanelManager {

    private final IFxApplication application;
    private Stage stage;
    private Scene scene;
    private GridPane layout;


    public PanelManager(IFxApplication application) {
        this.application = application;
    }

    public void createFrame(final Stage stage) {
        this.stage = stage;
    }

    public IFxApplication getApplication() {
        return this.application;
    }

    public Stage getStage() {
        return this.stage;
    }

    public Scene getScene() {
        return this.scene;
    }

    public GridPane getLayout() {
        return this.layout;
    }
}
