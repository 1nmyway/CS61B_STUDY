package gitlet;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Gitlet GUI - GUI interface based on Swing
 * Provides Git Bash-like interactive experience
 */
public class GitletGUI extends JFrame {
    private JTextArea outputArea;
    private JTextField commandField;
    private JTable fileTable;
    private DefaultTableModel fileTableModel;
    private JLabel statusLabel;
    private JComboBox<String> branchCombo;
    private DefaultComboBoxModel<String> branchComboModel;
    private GitletGUIManager guiManager;
    
    // Command history
    private List<String> commandHistory;
    private int historyIndex = -1;
    
    public GitletGUI() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        commandHistory = new ArrayList<>();
        guiManager = new GitletGUIManager(this);
        refreshAll();
    }
    
    private void initializeComponents() {
        // 主输出区域
        outputArea = new JTextArea(20, 60);
        outputArea.setEditable(false);
        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        outputArea.setBackground(Color.BLACK);
        outputArea.setForeground(Color.GREEN);
        
        // 命令输入框
        commandField = new JTextField();
        commandField.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        commandField.setBackground(Color.BLACK);
        commandField.setForeground(Color.WHITE);
        commandField.setCaretColor(Color.WHITE);
        
        // 文件表格
        String[] columnNames = {"文件名", "状态", "大小", "修改时间"};
        fileTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 表格不可编辑
            }
        };
        fileTable = new JTable(fileTableModel);
        fileTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        fileTable.setRowHeight(20);
        
        // 状态标签
        statusLabel = new JLabel("Gitlet GUI - 准备就绪");
        statusLabel.setBorder(BorderFactory.createLoweredBevelBorder());
        
        // 分支选择器
        branchComboModel = new DefaultComboBoxModel<>();
        branchCombo = new JComboBox<>(branchComboModel);
        
        // 设置外观
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void setupLayout() {
        setTitle("Gitlet GUI - 版本控制系统");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // 顶部状态栏
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(statusLabel, BorderLayout.WEST);
        topPanel.add(new JLabel("分支: "), BorderLayout.CENTER);
        topPanel.add(branchCombo, BorderLayout.EAST);
        topPanel.setBorder(BorderFactory.createEtchedBorder());
        
        // 主内容区域
        JSplitPane mainSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        
        // 左侧：文件浏览器
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(new TitledBorder("工作区文件"));
        leftPanel.add(new JScrollPane(fileTable), BorderLayout.CENTER);
        
        // 文件操作按钮
        JPanel fileButtonPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("添加到暂存区");
        JButton removeButton = new JButton("从暂存区移除");
        JButton refreshButton = new JButton("刷新");
        
        // 为按钮添加事件处理
        addButton.addActionListener(e -> addSelectedFile());
        removeButton.addActionListener(e -> removeSelectedFile());
        refreshButton.addActionListener(e -> refreshFileList());
        
        fileButtonPanel.add(addButton);
        fileButtonPanel.add(removeButton);
        fileButtonPanel.add(refreshButton);
        leftPanel.add(fileButtonPanel, BorderLayout.SOUTH);
        
        // 右侧：终端输出
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(new TitledBorder("终端输出"));
        rightPanel.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        
        // 命令输入区域
        JPanel commandPanel = new JPanel(new BorderLayout());
        commandPanel.add(new JLabel("giton> "), BorderLayout.WEST);
        commandPanel.add(commandField, BorderLayout.CENTER);
        
        JButton executeButton = new JButton("执行");
        commandPanel.add(executeButton, BorderLayout.EAST);
        
        rightPanel.add(commandPanel, BorderLayout.SOUTH);
        
        mainSplitPane.setLeftComponent(leftPanel);
        mainSplitPane.setRightComponent(rightPanel);
        mainSplitPane.setDividerLocation(300);
        
        // 底部快捷按钮
        JPanel bottomPanel = createQuickActionPanel();
        
        add(topPanel, BorderLayout.NORTH);
        add(mainSplitPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
        
        // 设置窗口大小
        setSize(1000, 700);
        setLocationRelativeTo(null);
    }
    
    private JPanel createQuickActionPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.setBorder(new TitledBorder("快捷操作"));
        
        JButton initButton = new JButton("初始化仓库");
        JButton statusButton = new JButton("查看状态");
        JButton logButton = new JButton("查看日志");
        JButton commitButton = new JButton("提交更改");
        JButton branchButton = new JButton("创建分支");
        
        panel.add(initButton);
        panel.add(statusButton);
        panel.add(logButton);
        panel.add(commitButton);
        panel.add(branchButton);
        
        // 为按钮添加事件处理
        initButton.addActionListener(e -> executeCommand("init"));
        statusButton.addActionListener(e -> executeCommand("status"));
        logButton.addActionListener(e -> executeCommand("log"));
        commitButton.addActionListener(e -> showCommitDialog());
        branchButton.addActionListener(e -> showBranchDialog());
        
        return panel;
    }
    
    private void setupEventHandlers() {
        // 命令输入框事件
        commandField.addActionListener(e -> {
            String command = commandField.getText().trim();
            if (!command.isEmpty()) {
                executeCommand(command);
                commandField.setText("");
            }
        });
        
        // 文件表格选择事件
        fileTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = fileTable.getSelectedRow();
                if (selectedRow >= 0) {
                    String fileName = (String) fileTableModel.getValueAt(selectedRow, 0);
                    commandField.setText("add " + fileName);
                }
            }
        });
        
        // 键盘快捷键
        setupKeyboardShortcuts();
    }
    
    private void setupKeyboardShortcuts() {
        // 上下箭头键浏览命令历史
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
        // 添加到历史记录
        commandHistory.add(command);
        historyIndex = commandHistory.size();
        
        // 显示命令
        appendOutput("giton> " + command + "\n");
        
        // 重定向标准输出
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        
        try {
            System.setOut(ps);
            System.setErr(ps);
            
            // 解析并执行命令
            String[] args = command.split("\\s+");
            Main.main(args);
            
        } catch (Exception e) {
            appendOutput("错误: " + e.getMessage() + "\n");
        } finally {
            // 恢复标准输出
            System.setOut(originalOut);
            System.setErr(originalErr);
            
            // 显示输出结果
            String output = baos.toString();
            if (!output.isEmpty()) {
                appendOutput(output);
            }
            
            // 刷新文件列表和分支列表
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
            guiManager.scanWorkingDirectory();
            Object[][] data = guiManager.getFileTableData();
            
            fileTableModel.setRowCount(0);
            for (Object[] row : data) {
                fileTableModel.addRow(row);
            }
        });
    }
    
    private void refreshBranchList() {
        SwingUtilities.invokeLater(() -> {
            branchComboModel.removeAllElements();
            List<String> branches = guiManager.getBranchList();
            for (String branch : branches) {
                branchComboModel.addElement(branch);
            }
            
            // 设置当前分支
            String currentBranch = guiManager.getCurrentBranch();
            branchCombo.setSelectedItem(currentBranch);
        });
    }
    
    private void updateStatus() {
        SwingUtilities.invokeLater(() -> {
            // 更新状态标签
            String status = guiManager.getRepositoryStatus();
            statusLabel.setText("Gitlet GUI - " + status);
        });
    }
    
    private void refreshAll() {
        refreshFileList();
        refreshBranchList();
        updateStatus();
    }
    
    private void showCommitDialog() {
        String message = JOptionPane.showInputDialog(this, "请输入提交信息:", "提交更改", JOptionPane.QUESTION_MESSAGE);
        if (message != null && !message.trim().isEmpty()) {
            executeCommand("commit " + message);
        }
    }
    
    private void showBranchDialog() {
        String branchName = JOptionPane.showInputDialog(this, "请输入分支名称:", "创建分支", JOptionPane.QUESTION_MESSAGE);
        if (branchName != null && !branchName.trim().isEmpty()) {
            executeCommand("branch " + branchName);
        }
    }
    
    private void addSelectedFile() {
        int selectedRow = fileTable.getSelectedRow();
        if (selectedRow >= 0) {
            String fileName = (String) fileTableModel.getValueAt(selectedRow, 0);
            executeCommand("add " + fileName);
        } else {
            JOptionPane.showMessageDialog(this, "请先选择一个文件", "提示", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void removeSelectedFile() {
        int selectedRow = fileTable.getSelectedRow();
        if (selectedRow >= 0) {
            String fileName = (String) fileTableModel.getValueAt(selectedRow, 0);
            executeCommand("rm " + fileName);
        } else {
            JOptionPane.showMessageDialog(this, "请先选择一个文件", "提示", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new GitletGUI().setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "启动 GUI 时发生错误: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
