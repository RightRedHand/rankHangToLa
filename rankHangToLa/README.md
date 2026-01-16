# 从夯到拉排名器

一个用于对图片进行排名的Web应用，支持图片上传、拖动排名、保存排名结果等功能。

## 📖 项目简介

"从夯到拉排名器"是一款直观易用的图片排名工具，帮助用户轻松对多张图片进行排序和分类。应用提供了5个排名等级，用户可以通过简单的拖放操作完成图片排序，并将结果保存以便后续查看。

## ✨ 功能特点

- **多等级排名**：支持5个排名等级（夯-红色、顶级-橙色、人上人-黄色、NPC-米色、拉-白色）
- **图片上传**：支持批量上传图片，自动显示在右侧待排名区域
- **拖拽排名**：通过简单的拖拽操作将图片移动到相应的排名区域
- **结果保存**：支持将排名结果保存为项目，方便后续查看和修改
- **项目管理**：支持加载已保存的排名项目，继续进行排名工作
- **响应式设计**：适配不同屏幕尺寸，提供良好的用户体验

## 🛠️ 技术栈

### 前端
- **Vue 3**：渐进式JavaScript框架
- **TypeScript**：类型安全的JavaScript超集
- **Vite**：下一代前端构建工具
- **Element Plus**：基于Vue 3的UI组件库
- **Axios**：HTTP客户端，用于API请求

### 后端
- **Java 17**：开发语言
- **Spring Boot**：Java Web框架
- **MyBatis**：持久层框架
- **MySQL**：关系型数据库

### 部署
- **Docker**：容器化平台
- **Docker Compose**：多容器编排工具
- **Nginx**：Web服务器和反向代理

## 📦 安装与运行

### 方式一：Docker部署（推荐）

使用Docker Compose一键部署应用：

```bash
git clone <仓库地址>
cd rankHangToLa
docker-compose up -d --build
```

应用启动后，通过以下地址访问：
```
http://localhost
```

**详细Docker部署指南**：请查看 [Docker部署指南](README.docker.md)

### 方式二：本地开发环境

#### 后端启动

1. **确保已安装Java 17和Maven**
2. **配置数据库**
   - 安装MySQL数据库
   - 创建数据库 `rank_tool`
   - 执行初始化SQL：`src/main/resources/sql/init.sql`
3. **修改配置文件**
   - 编辑 `src/main/resources/application.yml`，配置数据库连接信息
4. **启动后端服务**
   ```bash
   ./mvnw spring-boot:run
   ```

#### 前端启动

1. **确保已安装Node.js 16+**
2. **安装依赖**
   ```bash
   npm install
   ```
3. **启动前端开发服务器**
   ```bash
   npm run dev
   ```
4. **访问应用**
   ```
   http://localhost:5173
   ```

## 📂 项目结构

```
rankHangToLa/
├── src/              # 源代码
│   ├── frontend/     # 前端代码
│   │   ├── api/      # API调用
│   │   ├── components/ # 组件
│   │   ├── types/    # 类型定义
│   │   ├── App.vue   # 根组件
│   │   ├── main.ts   # 入口文件
│   │   └── style.css # 全局样式
│   └── main/         # 后端代码
│       ├── java/     # Java源代码
│       └── resources/ # 配置文件
├── public/           # 静态资源
├── docker-compose.yml # Docker编排配置
├── Dockerfile        # 后端Docker镜像构建文件
├── Dockerfile-frontend # 前端Docker镜像构建文件
├── nginx.conf        # Nginx配置文件
├── README.md         # 项目说明文档
├── README.docker.md  # Docker部署指南
└── ...               # 其他配置文件
```

## 🚀 使用说明

1. **创建排名项目**：点击"新建项目"按钮，输入项目名称
2. **上传图片**：点击"上传图片"按钮，选择要排名的图片
3. **拖动排名**：将右侧待排名区域的图片拖动到左侧的排名区域
4. **保存排名**：点击"保存"按钮，保存当前排名结果
5. **加载项目**：点击"加载项目"按钮，选择已保存的排名项目

## 📝 开发说明

### 前端开发

```bash
# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产版本
npm run build

# 预览生产版本
npm run preview
```

### 后端开发

```bash
# 编译项目
./mvnw compile

# 运行测试
./mvnw test

# 构建项目
./mvnw package

# 运行应用
./mvnw spring-boot:run
```

## 🎨 界面展示

### 主界面
- 左侧：排名区域，包含5个排名等级
- 右侧：待排名图片区域
- 顶部：操作按钮（新建项目、保存、加载项目等）

### 排名等级
1. **夯** - 红色：表示最差的等级
2. **顶级** - 橙色：表示非常差的等级
3. **人上人** - 黄色：表示一般的等级
4. **NPC** - 米色：表示良好的等级
5. **拉** - 白色：表示最好的等级

## 📄 许可证

本项目采用 [MIT License](LICENSE) 开源协议。

## 🤝 贡献

欢迎提交Issue和Pull Request来帮助改进这个项目！

## 📧 联系方式

如有问题或建议，请通过以下方式联系：
- Email: your-email@example.com
- GitHub Issues: [项目Issues页面](https://github.com/your-username/rankHangToLa/issues)

## 🙏 致谢

感谢所有为这个项目做出贡献的开发者们！

---

**最后更新时间**：2026-01-16
**版本**：1.0.0