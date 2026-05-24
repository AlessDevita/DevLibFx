package fr.alessdevita.devlibfx.panel;

import javafx.scene.Node;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

public class Panel implements IPanel {

    protected final GridPane layout = new GridPane();
    protected PanelManager manager;

    @Override
    public void init(final PanelManager manager) {
        this.manager = manager;
        this.prioritize(this.layout);
    }

    private void prioritize(final Node node) {
        GridPane.setHgrow(node, Priority.ALWAYS);
        GridPane.setVgrow(node, Priority.ALWAYS);
    }

    @Override
    public void onShow() {}

    @Override
    public GridPane getLayout() {
        return this.layout;
    }

    @Override
    public PanelManager getManager() {
        return this.manager;
    }
}
