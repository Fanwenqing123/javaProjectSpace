import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.Scanner;

public class InitDB {
    public static void main(String[] args) {
        // 数据库连接信息
        String url = "jdbc:mysql://localhost:3306/";
        String username = "root";
        String password = "123456";
        String dbName = "shopping_mall";
        
        Connection conn = null;
        Statement stmt = null;
        
        try {
            // 加载驱动
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("MySQL驱动加载成功！");
            
            // 连接到MySQL服务器（不指定数据库）
            conn = DriverManager.getConnection(url, username, password);
            System.out.println("成功连接到MySQL服务器！");
            
            stmt = conn.createStatement();
            
            // 创建数据库
            String createDbSql = "CREATE DATABASE IF NOT EXISTS " + dbName;
            stmt.executeUpdate(createDbSql);
            System.out.println("数据库 '" + dbName + "' 创建成功！");
            
            // 切换到新创建的数据库
            conn.setCatalog(dbName);
            System.out.println("已切换到数据库 '" + dbName + "'");
            
            // 读取并执行初始化脚本
            System.out.println("开始执行数据库初始化脚本...");
            
            // 用户表
            String createUserTable = "CREATE TABLE IF NOT EXISTS `user` (" +
                    "`id` INT PRIMARY KEY AUTO_INCREMENT," +
                    "`username` VARCHAR(50) NOT NULL UNIQUE," +
                    "`password` VARCHAR(100) NOT NULL," +
                    "`email` VARCHAR(100)," +
                    "`role` VARCHAR(20) DEFAULT 'user'," +
                    "`create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
            stmt.executeUpdate(createUserTable);
            System.out.println("用户表创建成功！");
            
            // 分类表
            String createCategoryTable = "CREATE TABLE IF NOT EXISTS `category` (" +
                    "`id` INT PRIMARY KEY AUTO_INCREMENT," +
                    "`name` VARCHAR(50) NOT NULL," +
                    "`create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
            stmt.executeUpdate(createCategoryTable);
            System.out.println("分类表创建成功！");
            
            // 商品表
            String createProductTable = "CREATE TABLE IF NOT EXISTS `product` (" +
                    "`id` INT PRIMARY KEY AUTO_INCREMENT," +
                    "`name` VARCHAR(100) NOT NULL," +
                    "`price` DECIMAL(10,2) NOT NULL," +
                    "`stock` INT DEFAULT 0," +
                    "`description` TEXT," +
                    "`image_url` VARCHAR(255)," +
                    "`category_id` INT," +
                    "`create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY (`category_id`) REFERENCES `category`(`id`) ON DELETE SET NULL ON UPDATE CASCADE" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
            stmt.executeUpdate(createProductTable);
            System.out.println("商品表创建成功！");
            
            // 插入测试数据
            // 测试分类
            stmt.executeUpdate("INSERT INTO `category` (`name`) VALUES ('电子产品'), ('服装'), ('食品');");
            System.out.println("测试分类数据插入成功！");
            
            // 测试商品
            stmt.executeUpdate("INSERT INTO `product` (`name`, `price`, `stock`, `description`, `category_id`) VALUES "+ 
                    "('iPhone 14', 6999.99, 100, '苹果手机', 1)," +
                    "('MacBook Pro', 12999.99, 50, '苹果笔记本电脑', 1)," +
                    "('T恤', 99.99, 200, '纯棉T恤', 2)," +
                    "('牛仔裤', 199.99, 150, '修身牛仔裤', 2)," +
                    "('巧克力', 29.99, 300, '进口巧克力', 3)," +
                    "('饼干', 19.99, 400, '奶油饼干', 3);");
            System.out.println("测试商品数据插入成功！");
            
            // 测试用户
            stmt.executeUpdate("INSERT INTO `user` (`username`, `password`, `email`, `role`) VALUES " +
                    "('user1', '123456', 'user1@example.com', 'user')," +
                    "('admin1', '123456', 'admin1@example.com', 'admin');");
            System.out.println("测试用户数据插入成功！");
            
            System.out.println("\n数据库初始化完成！");
            
        } catch (ClassNotFoundException e) {
            System.out.println("找不到MySQL驱动类！");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("数据库操作失败！");
            e.printStackTrace();
        } finally {
            // 关闭资源
            try {
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
                System.out.println("数据库连接已关闭！");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}