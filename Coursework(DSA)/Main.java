import controller.TableController;
import model.TableModel;
import view.TableView;

import javax.swing.*;

/**
 * Entry point for TableFlow.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TableModel model = new TableModel();
            TableView view = new TableView();
            new TableController(model, view);
            view.setVisible(true);
        });
    }
}