package gitlet;

/**
 * 文件统计信息数据模型
 */
public class FileStatistics {
    private int totalFiles;
    private int totalAccess;
    private double averageHeat;
    private String mostAccessedFile;
    private String highestHeatFile;
    
    public FileStatistics() {}
    
    // Getters and Setters
    public int getTotalFiles() {
        return totalFiles;
    }
    
    public void setTotalFiles(int totalFiles) {
        this.totalFiles = totalFiles;
    }
    
    public int getTotalAccess() {
        return totalAccess;
    }
    
    public void setTotalAccess(int totalAccess) {
        this.totalAccess = totalAccess;
    }
    
    public double getAverageHeat() {
        return averageHeat;
    }
    
    public void setAverageHeat(double averageHeat) {
        this.averageHeat = averageHeat;
    }
    
    public String getMostAccessedFile() {
        return mostAccessedFile;
    }
    
    public void setMostAccessedFile(String mostAccessedFile) {
        this.mostAccessedFile = mostAccessedFile;
    }
    
    public String getHighestHeatFile() {
        return highestHeatFile;
    }
    
    public void setHighestHeatFile(String highestHeatFile) {
        this.highestHeatFile = highestHeatFile;
    }
    
    @Override
    public String toString() {
        return String.format("文件统计:\n" +
                "  总文件数: %d\n" +
                "  总访问次数: %d\n" +
                "  平均热度: %.2f\n" +
                "  访问最多文件: %s\n" +
                "  热度最高文件: %s",
                totalFiles, totalAccess, averageHeat, 
                mostAccessedFile != null ? mostAccessedFile : "无",
                highestHeatFile != null ? highestHeatFile : "无");
    }
}
