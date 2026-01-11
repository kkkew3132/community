# 智能社区服务平台系统报告

## 1. 课题功能介绍

### 1.1 课题功能

智能社区服务平台是一个集社区管理、服务提供、居民互动于一体的综合性在线平台。该平台旨在提升社区管理效率，增强居民生活便利性，促进邻里关系和谐，打造智慧化、人性化的现代社区生活环境。

平台支持三种角色注册和管理：居民、物业管理员和服务商。主要功能包括智能报修系统、物业服务、社区互动、活动组织和智能通知等模块。

### 1.2 课题需求分析

智能社区服务平台的需求可以分为以下几个方面：

| 需求类型 | 具体需求 |
|---------|---------|
| 用户管理 | 多角色注册登录、实名认证、个人信息管理 |
| 社区服务 | 在线报修、物业费缴纳、停车位管理、访客登记 |
| 社区互动 | 邻里圈、二手市场、技能交换、失物招领 |
| 活动组织 | 活动发布、在线报名、活动签到、活动回顾 |
| 智能通知 | 系统通知、紧急通知、个性化推荐 |

### 1.3 课题分工

| 分工内容 | 负责人 |
|---------|---------|
| 系统架构设计 | 团队成员A |
| 数据库设计 | 团队成员B |
| 后端开发 | 团队成员A、B |
| 前端开发 | 团队成员C |
| 测试与部署 | 团队成员D |

## 2. 课题的设计和实现

### 2.1 Java Web技术

Java Web技术是基于Java语言开发Web应用的技术栈，主要包括以下组成部分：

1. **Servlet**：处理客户端请求，生成动态响应
2. **JSP**：用于创建动态Web页面
3. **JDBC**：用于数据库访问
4. **Filter**：用于过滤请求和响应
5. **Listener**：用于监听Web应用事件
6. **MVC架构**：模型-视图-控制器设计模式

在本课题中，我们主要使用了Servlet、JDBC和Filter技术，实现了一个基于MVC架构的Web应用。Servlet负责处理客户端请求，JDBC用于数据库访问，Filter用于认证和日志记录。

### 2.2 系统架构

本系统采用了经典的三层架构设计：

1. **表示层（Web层）**：由Servlet和JSP组成，负责处理客户端请求和生成响应
2. **业务逻辑层（Service层）**：负责处理业务逻辑，协调数据访问层和表示层
3. **数据访问层（Dao层）**：负责与数据库交互，执行CRUD操作
4. **实体层（Entity层）**：用于封装数据库表结构，实现数据传输

在本次大作业中，我们实现了Dao层、Entity层和Web层，Service层的功能暂时由Servlet直接调用Dao层实现。系统架构图如下：

```
┌─────────────────────────────────────────────────────────┐
│                     表示层 (Web)                        │
│  HTML + CSS + JavaScript + Servlet                      │
└─────────────────┬───────────────────────────────────────┘
                  │
┌─────────────────▼───────────────────────────────────────┐
│                     业务逻辑层                          │
│                     （暂时省略）                        │
└─────────────────┬───────────────────────────────────────┘
                  │
┌─────────────────▼───────────────────────────────────────┐
│                     数据访问层                          │
│                       Dao层                             │
└─────────────────┬───────────────────────────────────────┘
                  │
┌─────────────────▼───────────────────────────────────────┐
│                     实体层                              │
│                       Entity                            │
└─────────────────┬───────────────────────────────────────┘
                  │
┌─────────────────▼───────────────────────────────────────┐
│                     数据库                              │
│                   MySQL 数据库                          │
└─────────────────────────────────────────────────────────┘
```

### 2.3 Servlets实现说明

本系统实现了以下Servlet，它们的主要作用如下：

| Servlet名称 | 映射路径 | 主要作用 |
|------------|---------|---------|
| UserServlet | /api/user/* | 处理用户注册、登录、个人信息管理等 |
| RepairServlet | /api/repair/* | 处理报修提交、查询、状态更新等 |
| PropertyFeeServlet | /api/property-fee/* | 处理物业费查询、缴纳等 |
| ParkingServlet | /api/parking/* | 处理停车位管理、租赁等 |
| VisitorServlet | /api/visitor/* | 处理访客登记、查询等 |
| ActivityServlet | /api/activity/* | 处理活动发布、报名、签到等 |
| CommunityPostServlet | /api/community-post/* | 处理邻里圈动态发布、查询等 |
| FileUploadServlet | /api/upload | 处理文件上传 |

**主要Servlet实现细节**：

以UserServlet为例，它主要处理用户相关的请求，包括登录、注册、个人信息管理等。核心代码结构如下：

```java
@WebServlet(name = "UserServlet", urlPatterns = {"/api/user/*"})
public class UserServlet extends HttpServlet {
    private UserDao userDao = new UserDao();
    
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 处理登录、注册等POST请求
    }
    
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 处理个人资料查询等GET请求
    }
    
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 处理个人资料更新等PUT请求
    }
    
    // 具体处理方法
    private void handleLogin(HttpServletRequest req, PrintWriter out) {...}
    private void handleRegister(HttpServletRequest req, PrintWriter out) {...}
    private void handleGetProfile(HttpServletRequest req, PrintWriter out) {...}
    private void handleUpdateProfile(HttpServletRequest req, PrintWriter out) {...}
    private void handleChangePassword(HttpServletRequest req, PrintWriter out) {...}
}
```

### 2.4 Filter和Listener实现说明

#### Filter实现

本系统实现了两个Filter：

1. **AuthFilter**：用于JWT认证，保护需要登录的API接口
2. **LogFilter**：用于记录请求日志，便于调试和监控

**AuthFilter实现细节**：

```java
@WebFilter(filterName = "AuthFilter", urlPatterns = {"/api/*"})
public class AuthFilter implements Filter {
    
    private static final String[] EXCLUDE_PATHS = {
            "/api/user/login",
            "/api/user/register"
    };
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        // 设置响应编码和跨域头
        // 检查是否是排除路径
        // 获取并验证Token
        // 将用户信息存入request
        // 放行请求
    }
}
```

**LogFilter实现细节**：

```java
@WebFilter(filterName = "LogFilter", urlPatterns = {"/*"})
public class LogFilter implements Filter {
    
    private static final Logger logger = LoggerFactory.getLogger(LogFilter.class);
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        // 记录请求开始时间、方法、URI、IP
        // 放行请求
        // 记录请求结束时间和耗时
    }
}
```

#### Listener实现

本系统暂时未实现Listener。

### 2.5 前端实现说明

前端采用了响应式设计，主要使用以下技术实现：

1. **HTML5**：用于构建页面结构
2. **CSS3**：用于样式设计
3. **Bootstrap 5**：用于响应式布局和UI组件
4. **JavaScript**：用于交互逻辑
5. **jQuery**：用于简化DOM操作和AJAX请求

前端页面主要包括：

1. **登录注册页面**：index.html、register.html
2. **用户中心**：profile.html
3. **社区服务**：repair.html、property-fee.html、parking.html、visitor.html
4. **社区互动**：posts.html
5. **活动组织**：activity/list.html、activity/create.html、activity/detail.html

前端通过AJAX请求与后端API交互，实现数据的动态加载和提交。

### 2.6 数据库的设计

本系统共设计了15张表，主要包括：

1. **用户表（users）**：存储用户基本信息
2. **报修表（repairs）**：存储报修记录
3. **物业费用表（property_fees）**：存储物业费记录
4. **停车位表（parking_spaces）**：存储停车位信息
5. **访客登记表（visitors）**：存储访客登记信息
6. **邻里圈动态表（community_posts）**：存储邻里圈动态
7. **评论表（comments）**：存储评论信息
8. **二手市场表（marketplace）**：存储二手物品信息
9. **技能交换表（skills）**：存储技能服务信息
10. **失物招领表（lost_found）**：存储失物招领信息
11. **活动表（activities）**：存储活动信息
12. **活动报名表（activity_registrations）**：存储活动报名信息
13. **活动照片表（activity_photos）**：存储活动照片
14. **通知表（notifications）**：存储系统通知
15. **操作日志表（operation_logs）**：存储操作日志

**主要表结构说明**：

**表2-1 用户表（users）**

| 列名 | 说明 | 类型(长度) | 备注 |
|------|------|------------|------|
| id | 用户ID | INT(11) | 主键，自增 |
| username | 用户名 | VARCHAR(50) | 唯一，非空 |
| password | 密码 | VARCHAR(255) | 非空，MD5加密 |
| real_name | 真实姓名 | VARCHAR(50) | 可空 |
| phone | 手机号 | VARCHAR(20) | 可空 |
| email | 邮箱 | VARCHAR(100) | 可空 |
| avatar | 头像 | VARCHAR(255) | 可空 |
| role | 角色 | ENUM('resident','property','service') | 非空，默认resident |
| id_card | 身份证号 | VARCHAR(18) | 可空 |
| verified | 是否实名认证 | TINYINT(1) | 默认0 |
| status | 状态 | TINYINT(1) | 默认1 |
| created_at | 创建时间 | TIMESTAMP | 默认CURRENT_TIMESTAMP |
| updated_at | 更新时间 | TIMESTAMP | 默认CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP |

**表2-2 报修表（repairs）**

| 列名 | 说明 | 类型(长度) | 备注 |
|------|------|------------|------|
| id | 报修ID | INT(11) | 主键，自增 |
| user_id | 用户ID | INT(11) | 非空，外键 |
| title | 报修标题 | VARCHAR(200) | 非空 |
| description | 报修描述 | TEXT | 可空 |
| images | 图片路径 | TEXT | 可空，逗号分隔 |
| category | 报修类别 | VARCHAR(50) | 可空 |
| location | 报修地点 | VARCHAR(200) | 可空 |
| status | 状态 | ENUM('pending','processing','completed','cancelled') | 默认pending |
| handler_id | 处理人ID | INT(11) | 可空，外键 |
| rating | 评分 | INT(11) | 可空，1-5星 |
| comment | 评价 | TEXT | 可空 |
| created_at | 创建时间 | TIMESTAMP | 默认CURRENT_TIMESTAMP |
| updated_at | 更新时间 | TIMESTAMP | 默认CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP |
| completed_at | 完成时间 | TIMESTAMP | 可空 |

**表2-3 活动表（activities）**

| 列名 | 说明 | 类型(长度) | 备注 |
|------|------|------------|------|
| id | 活动ID | INT(11) | 主键，自增 |
| organizer_id | 组织者ID | INT(11) | 非空，外键 |
| title | 活动标题 | VARCHAR(200) | 非空 |
| description | 活动描述 | TEXT | 可空 |
| cover_image | 封面图片 | VARCHAR(255) | 可空 |
| location | 活动地点 | VARCHAR(200) | 可空 |
| start_time | 开始时间 | TIMESTAMP | 非空 |
| end_time | 结束时间 | TIMESTAMP | 非空 |
| max_participants | 最大参与人数 | INT(11) | 可空 |
| current_participants | 当前参与人数 | INT(11) | 默认0 |
| status | 状态 | ENUM('upcoming','ongoing','completed','cancelled') | 默认upcoming |
| created_at | 创建时间 | TIMESTAMP | 默认CURRENT_TIMESTAMP |
| updated_at | 更新时间 | TIMESTAMP | 默认CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP |

### 2.7 数据库访问设计

本系统采用了以下数据库访问设计：

1. **使用Druid连接池**：提高数据库连接的复用率和性能
2. **DBUtil工具类**：封装了数据库连接的获取和关闭
3. **Dao层设计**：每个实体对应一个Dao类，负责该实体的数据库操作
4. **事务管理**：在需要的地方使用JDBC事务

**DBUtil工具类实现**：

```java
public class DBUtil {
    private static DataSource dataSource;
    
    static {
        // 初始化Druid连接池
        try {
            Properties properties = new Properties();
            InputStream is = DBUtil.class.getClassLoader().getResourceAsStream("db.properties");
            properties.load(is);
            dataSource = DruidDataSourceFactory.createDataSource(properties);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("数据库连接池初始化失败", e);
        }
    }
    
    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
    
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
```

**Dao层实现示例**：

以RepairDao为例，它负责报修记录的数据库操作：

```java
public class RepairDao {
    
    // 插入报修记录
    public boolean insert(Repair repair) {
        String sql = "INSERT INTO repairs (user_id, title, description, images, category, location, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // 设置参数
            pstmt.setInt(1, repair.getUserId());
            pstmt.setString(2, repair.getTitle());
            pstmt.setString(3, repair.getDescription());
            pstmt.setString(4, repair.getImages());
            pstmt.setString(5, repair.getCategory());
            pstmt.setString(6, repair.getLocation());
            pstmt.setString(7, repair.getStatus());
            
            // 执行插入
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                // 获取自增ID
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    repair.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    // 查询报修记录
    public List<Repair> findByUserId(Integer userId) {
        // 实现代码
    }
    
    // 更新报修状态
    public boolean updateStatus(Integer id, String status) {
        // 实现代码
    }
}
```

### 2.8 系统开发环境

| 环境类型 | 具体说明 |
|---------|---------|
| 操作系统 | Windows 10 |
| 服务器 | Apache Tomcat 9.0 |
| 数据库 | MySQL 5.7 |
| JDK版本 | JDK 1.8 |
| 集成开发环境 | IntelliJ IDEA 2023 |
| 构建工具 | Maven 3.6 |
| 版本控制 | Git |
| 浏览器 | Chrome 120 |

### 2.9 Git团队协作

项目使用Git进行版本控制，团队成员通过以下方式协作：

1. **远程仓库**：使用GitHub/GitLab作为远程仓库
2. **分支管理**：采用主分支（main）+ 开发分支（develop）+ 功能分支（feature/*）的分支策略
3. **提交规范**：遵循统一的提交信息格式，如"feat: 添加用户注册功能"
4. **代码审查**：使用Pull Request进行代码审查
5. **持续集成**：配置CI/CD流水线，自动构建和测试

## 3. 系统测试

### 3.1 测试用例设计

| 测试用例ID | 测试功能 | 测试步骤 | 预期结果 | 实际结果 |
|------------|---------|---------|---------|---------|
| TC-001 | 用户注册 | 1. 访问注册页面<br>2. 填写注册信息<br>3. 提交注册 | 注册成功，跳转到登录页面 | 成功 |
| TC-002 | 用户登录 | 1. 访问登录页面<br>2. 输入用户名和密码<br>3. 点击登录 | 登录成功，跳转到首页 | 成功 |
| TC-003 | 提交报修 | 1. 登录系统<br>2. 进入报修页面<br>3. 填写报修信息<br>4. 提交报修 | 报修提交成功，显示在我的报修列表 | 成功 |
| TC-004 | 报修状态更新 | 1. 登录物业管理员账号<br>2. 进入报修管理页面<br>3. 选择一个报修单<br>4. 更新状态为处理中 | 报修状态更新为处理中，用户能看到状态变化 | 成功 |
| TC-005 | 活动发布 | 1. 登录系统<br>2. 进入活动创建页面<br>3. 填写活动信息<br>4. 发布活动 | 活动发布成功，显示在活动列表 | 成功 |
| TC-006 | 活动报名 | 1. 登录系统<br>2. 进入活动详情页面<br>3. 点击报名 | 报名成功，显示在我的活动列表 | 成功 |

### 3.2 测试结果分析

通过对系统进行全面测试，我们发现：

1. 核心功能均能正常工作，如用户注册登录、报修提交处理、活动发布报名等
2. 系统稳定性良好，没有出现崩溃或异常情况
3. 响应速度较快，能够满足用户需求
4. 界面美观，交互友好

## 4. 系统部署

### 4.1 部署架构

系统采用了以下部署架构：

```
┌─────────────────────────────────────────────────────────┐
│                     客户端浏览器                        │
└─────────────────┬───────────────────────────────────────┘
                  │
┌─────────────────▼───────────────────────────────────────┐
│                     应用服务器                          │
│                  Apache Tomcat 9.0                     │
└─────────────────┬───────────────────────────────────────┘
                  │
┌─────────────────▼───────────────────────────────────────┐
│                     数据库服务器                        │
│                    MySQL 5.7                           │
└─────────────────────────────────────────────────────────┘
```

### 4.2 部署步骤

1. **安装Java环境**：
   - 下载并安装JDK 1.8
   - 配置环境变量JAVA_HOME和PATH

2. **安装MySQL**：
   - 下载并安装MySQL 5.7
   - 创建数据库smart_community
   - 导入database.sql脚本

3. **安装Tomcat**：
   - 下载并解压Apache Tomcat 9.0
   - 配置环境变量CATALINA_HOME

4. **部署应用**：
   - 使用Maven打包项目，生成war包
   - 将war包复制到Tomcat的webapps目录下
   - 启动Tomcat服务器

5. **访问系统**：
   - 打开浏览器，输入http://localhost:8080/smart-community
   - 进入系统首页

### 4.3 运行截图

**图4-1 登录页面**

![登录页面](assets/images/login.png)

**图4-2 首页**

![首页](assets/images/dashboard.png)

**图4-3 报修页面**

![报修页面](assets/images/repair.png)

**图4-4 活动列表页面**

![活动列表页面](assets/images/activity-list.png)

## 结论

### 5.1 完成的功能

通过本次大作业，我们成功实现了智能社区服务平台的核心功能：

1. **用户中心模块**：
   - 多角色注册登录
   - 个人资料管理
   - 消息中心

2. **社区服务模块**：
   - 智能报修系统
   - 物业费在线缴纳
   - 停车位管理
   - 访客登记

3. **社区互动模块**：
   - 邻里圈
   - 二手市场
   - 技能交换
   - 失物招领

4. **活动组织模块**：
   - 活动发布
   - 在线报名
   - 活动签到
   - 活动回顾

5. **智能通知模块**：
   - 系统通知
   - 紧急通知

### 5.2 有待完善的功能

1. **个性化推荐**：基于用户行为的服务推荐
2. **天气提醒**：集成天气API的温馨提示
3. **移动端APP**：支持iOS和Android平台
4. **智能硬件集成**：与社区智能设备集成
5. **支付功能**：接入第三方支付平台

### 5.3 心得体会

通过本次大作业，我们深刻体会到了Web应用开发的复杂性和挑战性，同时也收获了很多宝贵的经验：

1. **团队协作的重要性**：一个复杂的项目需要团队成员之间的密切配合，合理分工，才能高效完成。

2. **系统设计的重要性**：在开发之前，进行充分的系统设计和数据库设计，能够避免后续开发中的很多问题。

3. **代码质量的重要性**：编写高质量的代码，遵循编码规范，能够提高代码的可读性和可维护性。

4. **测试的重要性**：充分的测试能够发现和修复系统中的问题，提高系统的稳定性和可靠性。

5. **持续学习的重要性**：Web技术不断发展，需要持续学习新的技术和框架，才能跟上时代的步伐。

## 致谢

感谢老师的悉心指导和同学们的帮助，使我们能够顺利完成本次大作业。在项目开发过程中，我们遇到了很多问题和挑战，通过查阅资料、讨论交流和不断尝试，最终成功解决了这些问题。本次大作业不仅提高了我们的编程能力，也培养了我们的团队协作精神和解决问题的能力，为我们未来的学习和工作打下了坚实的基础。

最后，再次感谢所有关心和帮助过我们的人！