package bookshop.ui;

import javax.swing.*;
import javax.swing.table.TableCellEditor;
import java.awt.*;
import java.util.EventObject;

/**
 * Handles CLICKS on the Edit/Delete buttons inside a table cell.
 * Swing automatically switches from the Renderer to this Editor the
 * moment the user clicks inside that cell.
 */
public class ActionButtonEditor extends AbstractCellEditor implements TableCellEditor {

    public interface ActionButtonListener {
        void onEdit(int row);
        void onDelete(int row);
    }

    private JPanel panel;
    private int currentRow;

    public ActionButtonEditor(ActionButtonListener listener) {
        panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 2));
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");

        editButton.addActionListener(e -> {
            fireEditingStopped(); // tells the table "editing this cell is finished"
            listener.onEdit(currentRow);
        });

        deleteButton.addActionListener(e -> {
            fireEditingStopped();
            listener.onDelete(currentRow);
        });

        panel.add(editButton);
        panel.add(deleteButton);
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value,
            boolean isSelected, int row, int column) {
        currentRow = row; // remember WHICH row was clicked
        return panel;
    }

    @Override
    public Object getCellEditorValue() {
        return null; // this cell doesn't produce an edited value, just an action
    }

    @Override
    public boolean isCellEditable(EventObject e) {
        return true;
    }
}