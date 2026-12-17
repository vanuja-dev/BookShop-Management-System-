package bookshop.ui;

import javax.swing.*;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

/**
 * Draws a small panel with "Edit" and "Delete" buttons inside a table cell.
 * This class is ONLY responsible for how the cell LOOKS - it does not
 * respond to clicks. Clicking is handled separately by ActionButtonEditor.
 */
public class ActionButtonRenderer extends JPanel implements TableCellRenderer {

    public ActionButtonRenderer() {
        setLayout(new FlowLayout(FlowLayout.CENTER, 4, 2));
        add(new JButton("Edit"));
        add(new JButton("Delete"));
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        return this;
    }
}