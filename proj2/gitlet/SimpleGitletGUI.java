package gitlet;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Simple Gitlet GUI - Basic Swing interface
 * Provides Git Bash-like interactive experience
 */
public class SimpleGitletGUI extends JFrame {
    private JTextArea outputArea;
    private JTextField commandField;
    private JList<String> fileList;
    private DefaultListModel<String> fileListModel;
    private JLabel statusLabel;
    private JComboBox<String> branchCombo;
    private DefaultComboBoxModel<String> branchComboModel;
    
    // Command history
    private List<String> commandHistory;
    private int historyIndex = -1;
    
    public SimpleGitletGUI() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        commandHistory = new ArrayList<>();
    }
    
    private void initializeComponents() {
        // Main output area
        outputArea = new JTextArea(20, 60);
        outputArea.setEditable(false);
        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        outputArea.setBackground(Color.BLACK);
        outputArea.setForeground(Color.GREEN);
        
        // Command input field
        commandField = new JTextField();
        commandField.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        commandField.setBackground(Color.BLACK);
        commandField.setForeground(Color.WHITE);
        commandField.setCaretColor(Color.WHITE);
        
        // File list
        fileListModel = new DefaultListModel<>();
        fileList = new JList<>(fileListModel);
        fileList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Status label
        statusLabel = new JLabel("Gitlet GUI - Ready");
        statusLabel.setBorder(BorderFactory.createLoweredBevelBorder());
        
        // Branch selector
        branchComboModel = new DefaultComboBoxModel<>();
        branchCombo = new JComboBox<>(branchComboModel);
        
        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void setupLayout() {
        setTitle("Gitlet GUI - Version Control System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // Top status bar
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(statusLabel, BorderLayout.WEST);
        topPanel.add(new JLabel("Branch: "), BorderLayout.CENTER);
        topPanel.add(branchCombo, BorderLayout.EAST);
        topPanel.setBorder(BorderFactory.createEtchedBorder());
        
        // Main content area
        JSplitPane mainSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        
        // Left: File browser
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(new TitledBorder("Working Directory Files"));
        leftPanel.add(new JScrollPane(fileList), BorderLayout.CENTER);
        
        // File operation buttons
        JPanel fileButtonPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("Add to Staging");
        JButton removeButton = new JButton("Remove from Staging");
        JButton refreshButton = new JButton("Refresh");
        
        fileButtonPanel.add(addButton);
        fileButtonPanel.add(removeButton);
        fileButtonPanel.add(refreshButton);
        leftPanel.add(fileButtonPanel, BorderLayout.SOUTH);
        
        // Right: Terminal output
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(new TitledBorder("Terminal Output"));
        rightPanel.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        
        // Command input area
        JPanel commandPanel = new JPanel(new BorderLayout());
        commandPanel.add(new JLabel("giton> "), BorderLayout.WEST);
        commandPanel.add(commandField, BorderLayout.CENTER);
        
        JButton executeButton = new JButton("Execute");
        commandPanel.add(executeButton, BorderLayout.EAST);
        
        rightPanel.add(commandPanel, BorderLayout.SOUTH);
        
        mainSplitPane.setLeftComponent(leftPanel);
        mainSplitPane.setRightComponent(rightPanel);
        mainSplitPane.setDividerLocation(300);
        
        // Bottom quick action panel
        JPanel bottomPanel = createQuickActionPanel();
        
        add(topPanel, BorderLayout.NORTH);
        add(mainSplitPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
        
        // Set window size
        setSize(1000, 700);
        setLocationRelativeTo(null);
    }
    
    private JPanel createQuickActionPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.setBorder(new TitledBorder("Quick Actions"));
        
        JButton initButton = new JButton("Initialize Repository");
        JButton statusButton = new JButton("Check Status");
        JButton logButton = new JButton("View Log");
        JButton commitButton = new JButton("Commit Changes");
        JButton branchButton = new JButton("Create Branch");
        
        panel.add(initButton);
        panel.add(statusButton);
        panel.add(logButton);
        panel.add(commitButton);
        panel.add(branchButton);
        
        // Add event handlers for buttons
        initButton.addActionListener(e -> executeCommand("init"));
        statusButton.addActionListener(e -> executeCommand("status"));
        logButton.addActionListener(e -> executeCommand("log"));
        commitButton.addActionListener(e -> showCommitDialog());
        branchButton.addActionListener(e -> showBranchDialog());
        
        return panel;
    }
    
    private void setupEventHandlers() {
        // Command input field events
        commandField.addActionListener(e -> {
            String command = commandField.getText().trim();
            if (!command.isEmpty()) {
                executeCommand(command);
                commandField.setText("");
            }
        });
        
        // File list double-click event
        fileList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selectedFile = fileList.getSelectedValue();
                if (selectedFile != null) {
                    commandField.setText("add " + selectedFile);
                }
            }
        });
        
        // Keyboard shortcuts
        setupKeyboardShortcuts();
    }
    
    private void setupKeyboardShortcuts() {
        // Up/Down arrow keys to browse command history
        commandField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_UP) {
                    if (historyIndex > 0) {
                        historyIndex--;
                        commandField.setText(commandHistory.get(historyIndex));
                    }
                } else if (e.getKeyCode() == java.awt.event.KeyEvent.VK_DOWN) {
                    if (historyIndex < commandHistory.size() - 1) {
                        historyIndex++;
                        commandField.setText(commandHistory.get(historyIndex));
                    } else if (historyIndex == commandHistory.size() - 1) {
                        historyIndex = commandHistory.size();
                        commandField.setText("");
                    }
                }
            }
        });
    }
    
    private void executeCommand(String command) {
        // Add to history
        commandHistory.add(command);
        historyIndex = commandHistory.size();
        
        // Display command
        appendOutput("giton> " + command + "\n");
        
        // Redirect standard output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        
        try {
            System.setOut(ps);
            System.setErr(ps);
            
            // Parse and execute command
            String[] args = command.split("\\s+");
            Main.main(args);
            
        } catch (Exception e) {
            appendOutput("Error: " + e.getMessage() + "\n");
        } finally {
            // Restore standard output
            System.setOut(originalOut);
            System.setErr(originalErr);
            
            // Display output result
            String output = baos.toString();
            if (!output.isEmpty()) {
                appendOutput(output);
            }
            
            // Refresh file list and branch list
            refreshFileList();
            refreshBranchList();
            updateStatus();
        }
    }
    
    private void appendOutput(String text) {
        SwingUtilities.invokeLater(() -> {
            outputArea.append(text);
            outputArea.setCaretPosition(outputArea.getDocument().getLength());
        });
    }
    
    private void refreshFileList() {
        SwingUtilities.invokeLater(() -> {
            fileListModel.clear();
            // Add some sample files for demonstration
            fileListModel.addElement("README.md");
            fileListModel.addElement("src/Main.java");
            fileListModel.addElement("test/Test.java");
            fileListModel.addElement("pom.xml");
            fileListModel.addElement("Makefile");
        });
    }
    
    private void refreshBranchList() {
        SwingUtilities.invokeLater(() -> {
            branchComboModel.removeAllElements();
            // Add sample branches
            branchComboModel.addElement("main");
            branchComboModel.addElement("develop");
            branchComboModel.addElement("feature");
        });
    }
    
    private void updateStatus() {
        SwingUtilities.invokeLater(() -> {
            // Update status label
            statusLabel.setText("Gitlet GUI - Command executed");
        });
    }
    
    private void showCommitDialog() {
        String message = JOptionPane.showInputDialog(this, "Enter commit message:", "Commit Changes", JOptionPane.QUESTION_MESSAGE);
        if (message != null && !message.trim().isEmpty()) {
            executeCommand("commit " + message);
        }
    }
    
    private void showBranchDialog() {
        String branchName = JOptionPane.showInputDialog(this, "Enter branch name:", "Create Branch", JOptionPane.QUESTION_MESSAGE);
        if (branchName != null && !branchName.trim().isEmpty()) {
            executeCommand("branch " + branchName);
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new SimpleGitletGUI().setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error starting GUI: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
