package bookshop.ui;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.awt.Desktop;
import java.io.File;

/**
 * Shared helper for every "create a PDF" button: asks where to save the file,
 * creates it, then offers to open it or print it.
 */
public class PdfActions {

    /** The work of writing the PDF file. */
    public interface PdfTask {
        void write(File file) throws Exception;
    }

    public static void saveWithDialog(Component parent, String suggestedName, PdfTask task) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save PDF");
        chooser.setSelectedFile(new File(chooser.getCurrentDirectory(), suggestedName));
        chooser.setFileFilter(new FileNameExtensionFilter("PDF files (*.pdf)", "pdf"));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return; // the user pressed Cancel
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getParentFile(), file.getName() + ".pdf");
        }

        if (file.exists()) {
            int answer = JOptionPane.showConfirmDialog(parent,
                    "\"" + file.getName() + "\" already exists. Do you want to replace it?",
                    "File already exists", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            task.write(file);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(), "Cannot create PDF", JOptionPane.ERROR_MESSAGE);
            return;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent,
                    "Could not create the PDF:\n" + ex.getMessage()
                            + "\n\n(If the file is open in another program, close it and try again.)",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        offerOpenOrPrint(parent, file);
    }

    private static void offerOpenOrPrint(Component parent, File file) {
        Object[] options = {"Open PDF", "Print", "Close"};
        int choice = JOptionPane.showOptionDialog(parent,
                "The PDF was saved successfully:\n" + file.getAbsolutePath(),
                "PDF Created", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, options, options[0]);

        if (choice == 0) {
            open(parent, file);
        } else if (choice == 1) {
            print(parent, file);
        }
    }

    private static void open(Component parent, File file) {
        try {
            if (!Desktop.isDesktopSupported()) {
                throw new UnsupportedOperationException("Opening files is not supported here.");
            }
            Desktop.getDesktop().open(file);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent,
                    "The PDF could not be opened automatically.\nYou can open it yourself from:\n" + file.getAbsolutePath(),
                    "Open PDF", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private static void print(Component parent, File file) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.PRINT)) {
                Desktop.getDesktop().print(file);
                return;
            }
        } catch (Exception ex) {
            // fall through to the message below
        }
        // Some computers have no "print" command for PDF files, so open it instead.
        JOptionPane.showMessageDialog(parent,
                "Direct printing is not available on this computer.\n"
                        + "The PDF will open now. Press Ctrl+P in the PDF viewer to print it.",
                "Print", JOptionPane.INFORMATION_MESSAGE);
        open(parent, file);
    }
}