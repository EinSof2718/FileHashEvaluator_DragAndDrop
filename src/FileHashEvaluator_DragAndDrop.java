import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

public class FileHashEvaluator_DragAndDrop extends JFrame {
    private static Color ACCENT = new Color(37,99,235);
    private static Color ZONE_BG = new Color(239, 246, 255);
    private JComboBox<String> algoDropdown;
    private JLabel statusLabel;
    private JTextArea resultArea;

    public FileHashEvaluator_DragAndDrop()
    {
        setTitle("File Hash Evaluator & Clipboard Copy");
        setSize(550, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center window on screen
        setLayout(new BorderLayout(10, 10));


        // Верх: выбор алгоритма
        JPanel topPanel = new JPanel(new BorderLayout(8, 0));
        topPanel.add(new JLabel("Algorithm:"), BorderLayout.WEST);
        algoDropdown = new JComboBox<>(new String[]{"SHA-256", "MD5", "SHA-1", "SHA-512", "SHA-384"});
        topPanel.add(algoDropdown, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);


        // Центр: зона перетаскивания
        JLabel dropZone = new JLabel("Drop a file here", SwingConstants.CENTER);
        dropZone.setFont(dropZone.getFont().deriveFont(Font.BOLD, 18f));
        dropZone.setOpaque(true);
        dropZone.setBackground(ZONE_BG);
        dropZone.setForeground(ACCENT);
        dropZone.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createDashedBorder(ACCENT, 2, 6, 4, true),BorderFactory.createEmptyBorder(20, 20, 20, 20)));


        dropZone.setTransferHandler(new TransferHandler() {
            @Override
            public boolean canImport(TransferSupport support) {
                return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
            }//canImport
            @Override
            @SuppressWarnings("unchecked")
            public boolean importData(TransferSupport support)
            {
                if (!canImport(support))
                    return false;
                try
                {
                    java.util.List<File> files = (List<File>) support.getTransferable().getTransferData(DataFlavor.javaFileListFlavor);
                    if (files != null && !files.isEmpty()) {
                        File dropped = files.get(0);
                        if (dropped.isDirectory())
                        {
                            showGuiError("A folder was dropped. Please drop a file.");
                            return false;
                        }//if
                        processFile(dropped);
                        return true;
                    }
                }
                catch (Exception e)
                {
                    JOptionPane.showMessageDialog(FileHashEvaluator_DragAndDrop.this,"Failed to process dropped file: " + e.getMessage(),"Error", JOptionPane.ERROR_MESSAGE);
                }
                return false;
            }//importData
        });
        add(dropZone, BorderLayout.CENTER);



        // Низ: статус и результат
        JPanel bottomPanel = new JPanel(new BorderLayout(6, 6));
        statusLabel = new JLabel("Ready. Drop a file to begin.");
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.ITALIC));
        bottomPanel.add(statusLabel, BorderLayout.NORTH);

        resultArea = new JTextArea(4, 40);
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(false);
        resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        bottomPanel.add(new JScrollPane(resultArea), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }//FileHashEvaluator_DragAndDrop

    private void processFile(File file)
    {
        String selectedAlgorithm = (String) algoDropdown.getSelectedItem();
        statusLabel.setText("Status: Calculating hash for " + file.getName() + "...");
        resultArea.setText("");

        new Thread(()->{
            try
            {
                String hashResult = calculateFileHash(file.getAbsolutePath(), selectedAlgorithm);
                copyToClipboard(hashResult);
                javax.swing.SwingUtilities.invokeLater(()->{
                    statusLabel.setText("Status: Success! Hash copied to your clipboard.");
                    resultArea.setText("File: " + file.getName() + "\n" + "Algorithm: " + selectedAlgorithm + "\n" + "Hash: " + hashResult);

                });
            }
            catch (NoSuchAlgorithmException e) {
                showGuiError("Unsupported algorithm context.");
            }
            catch (IOException e)
            {
                showGuiError("Error reading file: " + e.getMessage());
            }

        }).start();
    }//processFile

    private void showGuiError(String message)
    {
        statusLabel.setText("Error");
        resultArea.setText(message);
    }//showError


    public static String calculateFileHash(String filePath, String algorithm) throws NoSuchAlgorithmException, IOException
    {
        MessageDigest digest = MessageDigest.getInstance(algorithm);
        byte[] buffer = new byte[8192];
        int bytesRead;
        try (InputStream fis = new FileInputStream(filePath))
        {
            while ((bytesRead = fis.read(buffer)) != -1)
                digest.update(buffer, 0, bytesRead);
        }
        StringBuilder hex = new StringBuilder();
        for (byte b : digest.digest())
            hex.append(String.format("%02x", b));

        return hex.toString();
    }//calculateFileHash


    public static void copyToClipboard(String text)
    {
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(new StringSelection(text), null);
    }//copyToClipboard
}
