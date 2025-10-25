package gitlet;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据库管理器，负责SQLite数据库的连接和操作
 */
public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:gitlet.db";
    private static Connection connection = null;

    /**
     * 初始化数据库连接
     */
    /**
     * 初始化数据库连接
     */
    public static void initialize() throws ClassNotFoundException, SQLException {
        Class.forName("org.sqlite.JDBC");
        connection = DriverManager.getConnection(DB_URL);
        createTables();
        System.out.println("数据库连接成功");
    }



    /**
     * 创建数据库表
     */
    private static void createTables() throws SQLException {
        // 用户操作记录表
        String createUserOperationsTable = """
            CREATE TABLE IF NOT EXISTS user_operations (
                id INTEGER PRIMARY KEY ,
                operation_type TEXT NOT NULL,
                operation_details TEXT,
                file_name TEXT,
                commit_id TEXT,
                branch_name TEXT,
                timestamp DATETIME DEFAULT CURRENT_TIMESTAMP,
                user_name TEXT DEFAULT 'anonymous'
            )
        """;
        
        // 文件热度表
        String createFileHeatTable = """
            CREATE TABLE IF NOT EXISTS file_heat (
                id INTEGER PRIMARY KEY ,
                file_name TEXT NOT NULL,
                file_path TEXT,
                access_count INTEGER DEFAULT 0,
                last_accessed DATETIME,
                last_modified DATETIME,
                file_size INTEGER,
                heat_score REAL DEFAULT 0.0,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
            )
        """;
        
        Statement stmt = connection.createStatement();
        stmt.execute(createUserOperationsTable);
        stmt.execute(createFileHeatTable);
        stmt.close();
        
        System.out.println("数据库表创建成功");
    }
    
    /**
     * 记录用户操作
     */
    /**
     * 记录用户操作
     */
    public static void logUserOperation(String operationType, String operationDetails,
                                        String fileName, String commitId, String branchName) {
        try {
            // 添加连接检查
            if (connection == null || connection.isClosed()) {
                System.err.println("数据库连接未初始化或已关闭");
                return;
            }

            String sql = "INSERT INTO user_operations (operation_type, operation_details, file_name, commit_id, branch_name) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, operationType);
            pstmt.setString(2, operationDetails);
            pstmt.setString(3, fileName);
            pstmt.setString(4, commitId);
            pstmt.setString(5, branchName);
            pstmt.executeUpdate();
            pstmt.close();
        } catch (SQLException e) {
            System.err.println("记录用户操作失败: " + e.getMessage());
        }
    }


    /**
     * 更新文件热度
     */
    public static void updateFileHeat(String fileName, String filePath, long fileSize) {
        try {
            // 在这些方法的开始处添加
            if (connection == null || connection.isClosed()) {
                System.err.println("数据库连接未初始化或已关闭");
                // 根据方法返回类型返回适当值
                return; // 或 return new ArrayList<>(); 等
            }

            // 检查文件是否已存在
            String checkSql = "SELECT access_count FROM file_heat WHERE file_name = ?";
            PreparedStatement checkStmt = connection.prepareStatement(checkSql);
            checkStmt.setString(1, fileName);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next()) {
                // 文件已存在，更新访问次数和热度分数
                int currentCount = rs.getInt("access_count");
                String updateSql = """
                    UPDATE file_heat 
                    SET access_count = ?, 
                        last_accessed = CURRENT_TIMESTAMP,
                        file_size = ?,
                        heat_score = ?,
                        updated_at = CURRENT_TIMESTAMP
                    WHERE file_name = ?
                """;
                PreparedStatement updateStmt = connection.prepareStatement(updateSql);
                updateStmt.setInt(1, currentCount + 1);
                updateStmt.setLong(2, fileSize);
                updateStmt.setDouble(3, calculateHeatScore(currentCount + 1, fileSize));
                updateStmt.setString(4, fileName);
                updateStmt.executeUpdate();
                updateStmt.close();
            } else {
                // 文件不存在，插入新记录
                String insertSql = """
                    INSERT INTO file_heat (file_name, file_path, access_count, file_size, heat_score, last_accessed)
                    VALUES (?, ?, 1, ?, ?, CURRENT_TIMESTAMP)
                """;
                PreparedStatement insertStmt = connection.prepareStatement(insertSql);
                insertStmt.setString(1, fileName);
                insertStmt.setString(2, filePath);
                insertStmt.setLong(3, fileSize);
                insertStmt.setDouble(4, calculateHeatScore(1, fileSize));
                insertStmt.executeUpdate();
                insertStmt.close();
            }
            
            checkStmt.close();
            rs.close();
        } catch (SQLException e) {
            System.err.println("更新文件热度失败: " + e.getMessage());
        }
    }
    
    /**
     * 计算文件热度分数
     */
    private static double calculateHeatScore(int accessCount, long fileSize) {
        // 热度分数 = 访问次数 * 权重 - 文件大小惩罚
        double accessWeight = 10.0;
        double sizePenalty = fileSize / 1024.0 / 1024.0; // MB为单位
        return accessCount * accessWeight - sizePenalty;
    }
    
    /**
     * 获取最热门的文件
     */
    public static List<FileHeatInfo> getTopHotFiles(int limit) {
        List<FileHeatInfo> hotFiles = new ArrayList<>();
        try {
            String sql = "SELECT * FROM file_heat ORDER BY heat_score DESC LIMIT ?";
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                FileHeatInfo info = new FileHeatInfo();
                info.setFileName(rs.getString("file_name"));
                info.setFilePath(rs.getString("file_path"));
                info.setAccessCount(rs.getInt("access_count"));
                info.setHeatScore(rs.getDouble("heat_score"));
                info.setLastAccessed(rs.getTimestamp("last_accessed"));
                info.setFileSize(rs.getLong("file_size"));
                hotFiles.add(info);
            }
            
            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            System.err.println("获取热门文件失败: " + e.getMessage());
        }
        return hotFiles;
    }
    
    /**
     * 获取用户操作历史
     */
    public static List<UserOperation> getUserOperations(int limit) {
        List<UserOperation> operations = new ArrayList<>();
        try {
            String sql = "SELECT * FROM user_operations ORDER BY timestamp DESC LIMIT ?";
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                UserOperation operation = new UserOperation();
                operation.setId(rs.getInt("id"));
                operation.setOperationType(rs.getString("operation_type"));
                operation.setOperationDetails(rs.getString("operation_details"));
                operation.setFileName(rs.getString("file_name"));
                operation.setCommitId(rs.getString("commit_id"));
                operation.setBranchName(rs.getString("branch_name"));
                operation.setTimestamp(rs.getTimestamp("timestamp"));
                operation.setUserName(rs.getString("user_name"));
                operations.add(operation);
            }
            
            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            System.err.println("获取用户操作历史失败: " + e.getMessage());
        }
        return operations;
    }
    
    /**
     * 获取文件统计信息
     */
    public static FileStatistics getFileStatistics() {
        FileStatistics stats = new FileStatistics();
        try {
            // 总文件数
            String countSql = "SELECT COUNT(*) as total FROM file_heat";
            PreparedStatement countStmt = connection.prepareStatement(countSql);
            ResultSet countRs = countStmt.executeQuery();
            if (countRs.next()) {
                stats.setTotalFiles(countRs.getInt("total"));
            }
            countRs.close();
            countStmt.close();
            
            // 总访问次数
            String accessSql = "SELECT SUM(access_count) as total_access FROM file_heat";
            PreparedStatement accessStmt = connection.prepareStatement(accessSql);
            ResultSet accessRs = accessStmt.executeQuery();
            if (accessRs.next()) {
                stats.setTotalAccess(accessRs.getInt("total_access"));
            }
            accessRs.close();
            accessStmt.close();
            
            // 平均热度分数
            String heatSql = "SELECT AVG(heat_score) as avg_heat FROM file_heat";
            PreparedStatement heatStmt = connection.prepareStatement(heatSql);
            ResultSet heatRs = heatStmt.executeQuery();
            if (heatRs.next()) {
                stats.setAverageHeat(heatRs.getDouble("avg_heat"));
            }
            heatRs.close();
            heatStmt.close();
            
        } catch (SQLException e) {
            System.err.println("获取文件统计信息失败: " + e.getMessage());
        }
        return stats;
    }
    
    /**
     * 关闭数据库连接
     */
    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("数据库连接已关闭");
            }
        } catch (SQLException e) {
            System.err.println("关闭数据库连接失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取数据库连接
     */
    public static Connection getConnection() {
        return connection;
    }
    
    /**
     * 检查数据库连接是否有效
     */
    public static boolean isConnectionValid() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
