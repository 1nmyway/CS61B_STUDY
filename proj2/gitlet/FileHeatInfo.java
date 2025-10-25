package gitlet;

import java.sql.Timestamp;

/**
 * 文件热度信息数据模型
 */
public class FileHeatInfo {
    private int id;
    private String fileName;
    private String filePath;
    private int accessCount;
    private Timestamp lastAccessed;
    private Timestamp lastModified;
    private long fileSize;
    private double heatScore;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    
    public FileHeatInfo() {}
    
    public FileHeatInfo(String fileName, String filePath, int accessCount, double heatScore) {
        this.fileName = fileName;
        this.filePath = filePath;
        this.accessCount = accessCount;
        this.heatScore = heatScore;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getFileName() {
        return fileName;
    }
    
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    
    public String getFilePath() {
        return filePath;
    }
    
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
    
    public int getAccessCount() {
        return accessCount;
    }
    
    public void setAccessCount(int accessCount) {
        this.accessCount = accessCount;
    }
    
    public Timestamp getLastAccessed() {
        return lastAccessed;
    }
    
    public void setLastAccessed(Timestamp lastAccessed) {
        this.lastAccessed = lastAccessed;
    }
    
    public Timestamp getLastModified() {
        return lastModified;
    }
    
    public void setLastModified(Timestamp lastModified) {
        this.lastModified = lastModified;
    }
    
    public long getFileSize() {
        return fileSize;
    }
    
    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }
    
    public double getHeatScore() {
        return heatScore;
    }
    
    public void setHeatScore(double heatScore) {
        this.heatScore = heatScore;
    }
    
    public Timestamp getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
    
    public Timestamp getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    @Override
    public String toString() {
        return String.format("文件: %s | 访问次数: %d | 热度分数: %.2f | 大小: %d bytes", 
                fileName, accessCount, heatScore, fileSize);
    }
}
