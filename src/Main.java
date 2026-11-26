import javax.swing.*;

public class Main
{
    public static void main(String[] args) {
        try
        {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fallback gracefully
        }
        // Start the application layout frame
        javax.swing.SwingUtilities.invokeLater(() -> {new FileHashEvaluator_DragAndDrop().setVisible(true); });


    }

}