package fr.alessdevita.devlibfx.panel;

import javafx.scene.layout.GridPane;

public interface IPanel {

    void init(final PanelManager manager);
    void onShow();
    GridPane getLayout();
    PanelManager getManager();

}
