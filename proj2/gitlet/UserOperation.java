package gitlet;

import java.sql.Timestamp;

/**
 * 用户操作记录数据模型
 */
public class UserOperation {
    private int id;
    private String operationType;
    private String operationDetails;
    private String fileName;
    private String commitId;
    private String branchName;
    private Timestamp timestamp;
    private String userName;
    
    public UserOperation() {}
    
    public UserOperation(String operationType, String operationDetails, String fileName, 
                        String commitId, String branchName) {
        this.operationType = operationType;
        this.operationDetails = operationDetails;
        this.fileName = fileName;
        this.commitId = commitId;
        this.branchName = branchName;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getOperationType() {
        return operationType;
    }
    
    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }
    
    public String getOperationDetails() {
        return operationDetails;
    }
    
    public void setOperationDetails(String operationDetails) {
        this.operationDetails = operationDetails;
    }
    
    public String getFileName() {
        return fileName;
    }
    
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    
    public String getCommitId() {
        return commitId;
    }
    
    public void setCommitId(String commitId) {
        this.commitId = commitId;
    }
    
    public String getBranchName() {
        return branchName;
    }
    
    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }
    
    public Timestamp getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getUserName() {
        return userName;
    }
    
    public void setUserName(String userName) {
        this.userName = userName;
    }
    
    @Override
    public String toString() {
        return String.format("[%s] %s - %s (%s)", 
                timestamp, operationType, fileName != null ? fileName : "N/A", branchName);
    }
}
