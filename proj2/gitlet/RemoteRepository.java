package gitlet;

import java.io.*;
import java.nio.file.*;
import java.util.*;

import static gitlet.Utils.*;

/**
 * 远程仓库管理器，处理本地文件系统作为远程存储
 */
public class RemoteRepository {
    
    private static final String REMOTE_CONFIG_FILE = ".gitlet/remote";
    private static final String REMOTE_REF_DIR = "refs/remotes";
    
    /**
     * 添加远程仓库
     */
    public static void addRemote(String remoteName, String remotePath) {
        try {
            // 创建远程配置目录
            File remoteConfigDir = join(Repository.GITLET_DIR, "remotes");
            if (!remoteConfigDir.exists()) {
                remoteConfigDir.mkdir();
            }
            
            // 创建远程配置目录
            File remoteDir = join(remoteConfigDir, remoteName);
            if (!remoteDir.exists()) {
                remoteDir.mkdir();
            }
            
            // 保存远程路径配置
            File configFile = join(remoteDir, "url");
            writeContents(configFile, remotePath);
            
            // 创建远程引用目录
            File remoteRefDir = join(remoteDir, "refs");
            if (!remoteRefDir.exists()) {
                remoteRefDir.mkdir();
            }
            
            System.out.println("远程仓库 '" + remoteName + "' 已添加到 " + remotePath);
            
        } catch (Exception e) {
            System.out.println("添加远程仓库失败: " + e.getMessage());
        }
    }
    
    /**
     * 移除远程仓库
     */
    public static void removeRemote(String remoteName) {
        try {
            File remoteDir = join(Repository.GITLET_DIR, "remotes", remoteName);
            if (remoteDir.exists()) {
                deleteAllFiles(remoteDir);
                remoteDir.delete();
                System.out.println("远程仓库 '" + remoteName + "' 已移除");
            } else {
                System.out.println("远程仓库 '" + remoteName + "' 不存在");
            }
        } catch (Exception e) {
            System.out.println("移除远程仓库失败: " + e.getMessage());
        }
    }
    
    /**
     * 列出所有远程仓库
     */
    public static void listRemotes() {
        try {
            File remotesDir = join(Repository.GITLET_DIR, "remotes");
            if (!remotesDir.exists()) {
                System.out.println("暂无远程仓库");
                return;
            }
            
            File[] remoteDirs = remotesDir.listFiles();
            if (remoteDirs == null || remoteDirs.length == 0) {
                System.out.println("暂无远程仓库");
                return;
            }
            
            System.out.println("=== 远程仓库列表 ===");
            for (File remoteDir : remoteDirs) {
                if (remoteDir.isDirectory()) {
                    File urlFile = join(remoteDir, "url");
                    if (urlFile.exists()) {
                        String url = readContentsAsString(urlFile);
                        System.out.println(remoteDir.getName() + " -> " + url);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("列出远程仓库失败: " + e.getMessage());
        }
    }
    
    /**
     * 推送到远程仓库
     */
    public static void push(String remoteName, String branchName) {
        try {
            // 检查远程仓库是否存在
            File remoteDir = join(Repository.GITLET_DIR, "remotes", remoteName);
            if (!remoteDir.exists()) {
                System.out.println("远程仓库 '" + remoteName + "' 不存在");
                return;
            }
            
            // 获取远程路径
            File urlFile = join(remoteDir, "url");
            if (!urlFile.exists()) {
                System.out.println("远程仓库配置不完整");
                return;
            }
            
            String remotePath = readContentsAsString(urlFile);
            File remoteRepo = new File(remotePath);
            
            // 检查远程路径是否存在
            if (!remoteRepo.exists()) {
                System.out.println("远程路径不存在: " + remotePath);
                return;
            }
            
            // 检查远程仓库是否为Gitlet仓库
            File remoteGitletDir = join(remoteRepo, ".gitlet");
            if (!remoteGitletDir.exists()) {
                System.out.println("远程路径不是Gitlet仓库: " + remotePath);
                return;
            }
            
            // 获取当前分支的最新提交
            String currentCommitId = readContentsAsString(Repository.HEAD_FILE);
            if (currentCommitId == null || currentCommitId.isEmpty()) {
                System.out.println("当前分支没有提交");
                return;
            }
            
            // 复制提交对象到远程仓库
            copyCommitToRemote(currentCommitId, remotePath);
            
            // 更新远程分支引用
            updateRemoteBranch(remoteName, branchName, currentCommitId);
            
            // 记录推送操作
            DatabaseManager.logUserOperation("push", "Pushed to " + remoteName, 
                null, currentCommitId, branchName);
            
            System.out.println("成功推送到远程仓库 '" + remoteName + "' 分支 '" + branchName + "'");
            
        } catch (Exception e) {
            System.out.println("推送失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 从远程仓库拉取
     */
    public static void pull(String remoteName, String branchName) {
        try {
            // 检查远程仓库是否存在
            File remoteDir = join(Repository.GITLET_DIR, "remotes", remoteName);
            if (!remoteDir.exists()) {
                System.out.println("远程仓库 '" + remoteName + "' 不存在");
                return;
            }
            
            // 获取远程路径
            File urlFile = join(remoteDir, "url");
            if (!urlFile.exists()) {
                System.out.println("远程仓库配置不完整");
                return;
            }
            
            String remotePath = readContentsAsString(urlFile);
            File remoteRepo = new File(remotePath);
            
            // 检查远程路径是否存在
            if (!remoteRepo.exists()) {
                System.out.println("远程路径不存在: " + remotePath);
                return;
            }
            
            // 获取远程分支的最新提交
            String remoteCommitId = getRemoteBranchCommit(remoteName, branchName);
            if (remoteCommitId == null || remoteCommitId.isEmpty()) {
                System.out.println("远程分支 '" + branchName + "' 没有提交");
                return;
            }
            
            // 复制远程提交到本地
            copyCommitFromRemote(remoteCommitId, remotePath);
            
            // 更新本地分支
            updateLocalBranch(branchName, remoteCommitId);
            
            // 记录拉取操作
            DatabaseManager.logUserOperation("pull", "Pulled from " + remoteName, 
                null, remoteCommitId, branchName);
            
            System.out.println("成功从远程仓库 '" + remoteName + "' 拉取分支 '" + branchName + "'");
            
        } catch (Exception e) {
            System.out.println("拉取失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 复制提交对象到远程仓库
     */
    private static void copyCommitToRemote(String commitId, String remotePath) throws IOException {
        // 复制提交文件
        File localCommitFile = join(Repository.COMMIT_DIR, commitId);
        File remoteCommitFile = join(remotePath, ".gitlet", "objects", "commit", commitId);
        
        if (localCommitFile.exists()) {
            // 确保远程目录存在
            remoteCommitFile.getParentFile().mkdirs();
            Files.copy(localCommitFile.toPath(), remoteCommitFile.toPath(), 
                StandardCopyOption.REPLACE_EXISTING);
            
            // 复制相关的Blob文件
            Commit commit = readObject(localCommitFile, Commit.class);
            if (commit.blobID != null) {
                for (String blobId : commit.blobID) {
                    File localBlobFile = join(Repository.BLOB_DIR, blobId);
                    File remoteBlobFile = join(remotePath, ".gitlet", "objects", "blob", blobId);
                    
                    if (localBlobFile.exists()) {
                        remoteBlobFile.getParentFile().mkdirs();
                        Files.copy(localBlobFile.toPath(), remoteBlobFile.toPath(), 
                            StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            }
            
            // 递归复制父提交
            if (commit.parents != null) {
                for (Commit parent : commit.parents) {
                    if (parent != null && parent.ID != null && !parent.ID.isEmpty()) {
                        copyCommitToRemote(parent.ID, remotePath);
                    }
                }
            }
        }
    }
    
    /**
     * 从远程仓库复制提交对象
     */
    private static void copyCommitFromRemote(String commitId, String remotePath) throws IOException {
        // 复制提交文件
        File remoteCommitFile = join(remotePath, ".gitlet", "objects", "commit", commitId);
        File localCommitFile = join(Repository.COMMIT_DIR, commitId);
        
        if (remoteCommitFile.exists() && !localCommitFile.exists()) {
            // 确保本地目录存在
            localCommitFile.getParentFile().mkdirs();
            Files.copy(remoteCommitFile.toPath(), localCommitFile.toPath(), 
                StandardCopyOption.REPLACE_EXISTING);
            
            // 复制相关的Blob文件
            Commit commit = readObject(remoteCommitFile, Commit.class);
            if (commit.blobID != null) {
                for (String blobId : commit.blobID) {
                    File remoteBlobFile = join(remotePath, ".gitlet", "objects", "blob", blobId);
                    File localBlobFile = join(Repository.BLOB_DIR, blobId);
                    
                    if (remoteBlobFile.exists() && !localBlobFile.exists()) {
                        localBlobFile.getParentFile().mkdirs();
                        Files.copy(remoteBlobFile.toPath(), localBlobFile.toPath(), 
                            StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            }
            
            // 递归复制父提交
            if (commit.parents != null) {
                for (Commit parent : commit.parents) {
                    if (parent != null && parent.ID != null && !parent.ID.isEmpty()) {
                        copyCommitFromRemote(parent.ID, remotePath);
                    }
                }
            }
        }
    }
    
    /**
     * 更新远程分支引用
     */
    private static void updateRemoteBranch(String remoteName, String branchName, String commitId) throws IOException {
        File remoteRefFile = join(Repository.GITLET_DIR, "remotes", remoteName, "refs", branchName);
        remoteRefFile.getParentFile().mkdirs();
        writeContents(remoteRefFile, commitId);
    }
    
    /**
     * 获取远程分支提交ID
     */
    private static String getRemoteBranchCommit(String remoteName, String branchName) {
        try {
            File remoteRefFile = join(Repository.GITLET_DIR, "remotes", remoteName, "refs", branchName);
            if (remoteRefFile.exists()) {
                return readContentsAsString(remoteRefFile);
            }
        } catch (Exception e) {
            // 忽略错误
        }
        return null;
    }
    
    /**
     * 更新本地分支
     */
    private static void updateLocalBranch(String branchName, String commitId) throws IOException {
        // 更新分支引用
        File branchFile = join(Repository.HEADS_DIR, branchName);
        if (!branchFile.exists()) {
            branchFile.createNewFile();
        }
        writeContents(branchFile, commitId);
        
        // 更新HEAD
        writeContents(Repository.HEAD_FILE, commitId);
    }
    
    /**
     * 删除所有文件（递归）
     */
    private static void deleteAllFiles(File dir) {
        if (dir.exists()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        deleteAllFiles(file);
                    }
                    file.delete();
                }
            }
        }
    }
}
