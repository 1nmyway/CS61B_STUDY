package gitlet;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;

/**
 * Gitlet GUI 管理器 - 提供文件系统集成和状态管理
 */
public class GitletGUIManager {
    private GitletGUI gui;
    private File currentDirectory;
    private Map<String, String> fileStatusMap;
    
    public GitletGUIManager(GitletGUI gui) {
        this.gui = gui;
        this.currentDirectory = new File(System.getProperty("user.dir"));
        this.fileStatusMap = new HashMap<>();
    }
    
    /**
     * 扫描工作区文件并更新状态
     */
    public void scanWorkingDirectory() {
        fileStatusMap.clear();
        
        try {
            Files.walk(currentDirectory.toPath())
                .filter(Files::isRegularFile)
                .filter(path -> !path.toString().contains(".gitlet"))
                .forEach(path -> {
                    String relativePath = currentDirectory.toPath().relativize(path).toString();
                    fileStatusMap.put(relativePath, getFileStatus(path.toFile()));
                });
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * 获取文件状态
     */
    private String getFileStatus(File file) {
        // 这里可以集成 Gitlet 的状态检查逻辑
        // 暂时返回基本状态
        if (file.exists()) {
            return "已修改";
        }
        return "未知";
    }
    
    /**
     * 获取文件列表数据
     */
    public Object[][] getFileTableData() {
        List<Object[]> data = new ArrayList<>();
        
        for (Map.Entry<String, String> entry : fileStatusMap.entrySet()) {
            String fileName = entry.getKey();
            String status = entry.getValue();
            String size = getFileSize(fileName);
            String lastModified = getLastModified(fileName);
            
            data.add(new Object[]{fileName, status, size, lastModified});
        }
        
        return data.toArray(new Object[0][]);
    }
    
    private String getFileSize(String fileName) {
        try {
            File file = new File(currentDirectory, fileName);
            if (file.exists()) {
                long size = file.length();
                if (size < 1024) {
                    return size + " B";
                } else if (size < 1024 * 1024) {
                    return String.format("%.1f KB", size / 1024.0);
                } else {
                    return String.format("%.1f MB", size / (1024.0 * 1024.0));
                }
            }
        } catch (Exception e) {
            // 忽略错误
        }
        return "未知";
    }
    
    private String getLastModified(String fileName) {
        try {
            File file = new File(currentDirectory, fileName);
            if (file.exists()) {
                Date date = new Date(file.lastModified());
                return String.format("%tY-%tm-%td %tH:%tM", date, date, date, date, date);
            }
        } catch (Exception e) {
            // 忽略错误
        }
        return "未知";
    }
    
    /**
     * 获取分支列表
     */
    public List<String> getBranchList() {
        List<String> branches = new ArrayList<>();
        
        // 检查 .gitlet 目录
        File gitletDir = new File(currentDirectory, ".gitlet");
        if (gitletDir.exists()) {
            File refsDir = new File(gitletDir, "refs/heads");
            if (refsDir.exists()) {
                File[] branchFiles = refsDir.listFiles();
                if (branchFiles != null) {
                    for (File branchFile : branchFiles) {
                        branches.add(branchFile.getName());
                    }
                }
            }
        }
        
        if (branches.isEmpty()) {
            branches.add("main");
        }
        
        return branches;
    }
    
    /**
     * 获取当前分支
     */
    public String getCurrentBranch() {
        File gitletDir = new File(currentDirectory, ".gitlet");
        if (gitletDir.exists()) {
            File headFile = new File(gitletDir, "HEAD");
            if (headFile.exists()) {
                // 修复后代码
                String headContent = "";
                try (BufferedReader reader = Files.newBufferedReader(headFile.toPath())) {
                    headContent = reader.readLine();
                    if (headContent != null) {
                        headContent = headContent.trim();
                    }
                } catch (IOException e) {
                    // 忽略错误或记录日志
                }
                if (headContent.startsWith("refs/heads/")) {
                    return headContent.substring("refs/heads/".length());
                }
            }
        }
        return "main";
    }
    
    /**
     * 获取仓库状态信息
     */
    public String getRepositoryStatus() {
        File gitletDir = new File(currentDirectory, ".gitlet");
        if (!gitletDir.exists()) {
            return "未初始化";
        }
        
        String currentBranch = getCurrentBranch();
        int fileCount = fileStatusMap.size();
        int modifiedCount = (int) fileStatusMap.values().stream()
            .filter(status -> status.equals("已修改"))
            .count();
        
        return String.format("分支: %s | 文件: %d | 已修改: %d", 
                           currentBranch, fileCount, modifiedCount);
    }
}
