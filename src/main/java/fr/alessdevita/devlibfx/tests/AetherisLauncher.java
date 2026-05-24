package fr.alessdevita.devlibfx.tests;

import fr.alessdevita.devlibfx.IFxApplication;
import fr.alessdevita.devlibfx.panel.PanelManager;
import javafx.stage.Stage;

public class AetherisLauncher implements IFxApplication {

    private PanelManager panelManager;

    @Override
    public void init(final Stage stage) {
        this.panelManager = new PanelManager(this);
    }

    @Override
    public PanelManager getPanelManager() {
        return this.panelManager;
    }
}
