# 游泳馆票务与泳客管理系统

## 项目简介

本系统基于 SpringBoot + MyBatis-Plus + MySQL + Vue.js 技术栈构建，旨在提升游泳馆运营效率，优化泳客体验。系统实现了票务销售、会员管理、入场核销、储物柜管理、课程管理和经营数据分析等核心功能。

## 技术栈

### 后端
- **Spring Boot** 2.7.14
- **MyBatis-Plus** 3.5.3.1
- **MySQL** 8.0+
- **Druid** 数据源
- **JWT** 认证
- **Hutool** 工具类

### 前端
- **Vue.js** 3.3.4
- **Vue Router** 4.2.5
- **Pinia** 2.1.7
- **Element Plus** 2.4.4
- **Axios** 1.6.2
- **ECharts** 5.4.3
- **Vite** 5.0.8
- **Sass** 1.77.0

## 功能模块

### 1. 票务销售管理
- ✅ 支持单次票、次卡、月卡、季卡、年卡等多种票务类型
- ✅ 在线销售和窗口销售两种销售方式
- ✅ 灵活的定价和促销活动管理
- ✅ 销售记录查询（支持销售类型、销售时间范围筛选）
- ✅ 会员绑定规则：次卡和单次票不可绑定会员，月卡/季卡/年卡必须绑定会员
- ✅ 会员卡续费逻辑：自动计算新卡有效期

### 2. 会员信息管理
- ✅ 会员档案管理（姓名、手机号、性别、生日等）
- ✅ 会员编号自动生成
- ✅ 手机号格式验证（11位数字）
- ✅ 消费记录查询
- ✅ 会员卡信息管理（显示会员卡类型、有效期等）
- ✅ 会员等级和积分管理（积分根据消费自动增长，不可手动修改）
- ✅ 累计消费统计

### 3. 入场核销管理
- ✅ 闸机或手持设备快速核验
- ✅ 支持会员卡和单次票两种入场方式
- ✅ 自动识别入场类型
- ✅ 实时更新入场人数
- ✅ 场内泳客数量统计
- ✅ 入场/出场记录查询
- ✅ 显示会员编号、会员卡编号、销售单编号（替代ID显示）

### 4. 储物柜管理
- ✅ 储物柜分配和使用
- ✅ 状态监控（空闲/使用中/故障）
- ✅ 支持手环和二维码两种开锁方式
- ✅ 分配时只需绑定手环号或二维码
- ✅ 释放时自动重置所有相关字段（开锁方式、绑定码、开始时间）
- ✅ 使用记录查询

### 5. 游泳课程管理
- ✅ 教练管理（教练等级下拉选择：初级、中级、高级、特级、国家级）
- ✅ 课程发布和管理
- ✅ 学员报名（使用会员编号替代会员ID）
- ✅ 课时记录和签到
- ✅ 考勤状态管理（未签到/已签到/请假/缺勤）
- ✅ 课程状态管理（报名中/进行中/已结课/已取消）

### 6. 经营数据分析
- ✅ 仪表盘数据展示（今日数据、当前场内人数、最近7天趋势）
- ✅ 日/月/年统计数据查询
- ✅ 数据汇总展示（票务销售、课程销售、入场人数等）
- ✅ 数据可视化图表（入场人数趋势、销售金额趋势）
- ✅ 详细数据表格展示
- ✅ 自动生成缺失的统计数据

## 项目结构

```
swimmingPoolSystem/
├── backend/                 # 后端项目
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/swimmingpool/
│   │       │       ├── common/        # 通用类（Result、PageResult、BaseEntity）
│   │       │       ├── config/        # 配置类（MyBatis-Plus、跨域等）
│   │       │       ├── controller/   # 控制器（REST API）
│   │       │       ├── dto/           # 数据传输对象
│   │       │       ├── entity/        # 实体类
│   │       │       ├── exception/    # 异常处理（BusinessException、GlobalExceptionHandler）
│   │       │       ├── mapper/        # Mapper接口
│   │       │       ├── service/       # 服务层（接口和实现）
│   │       │       └── vo/           # 视图对象
│   │       └── resources/
│   │           └── application.yml   # 配置文件
│   └── pom.xml
├── frontend/                # 前端项目
│   ├── src/
│   │   ├── api/            # API接口封装
│   │   ├── assets/         # 静态资源
│   │   ├── components/     # 组件
│   │   ├── router/         # 路由配置
│   │   ├── store/          # 状态管理
│   │   ├── utils/          # 工具类（request拦截器）
│   │   └── views/          # 页面
│   │       ├── course/     # 课程管理
│   │       ├── entry/      # 入场核销
│   │       ├── locker/     # 储物柜管理
│   │       ├── member/     # 会员管理
│   │       ├── statistics/ # 数据分析
│   │       └── ticket/     # 票务管理
│   ├── package.json
│   └── vite.config.js
├── database/               # 数据库脚本
│   └── swimming_pool.sql   # 完整的数据库DDL
└── README.md
```

## 快速开始

### 环境要求
- **JDK** 1.8+
- **Maven** 3.6+
- **Node.js** 18+（推荐使用 nvm 管理版本）
- **MySQL** 8.0+

### 数据库配置

1. **创建数据库**：
```sql
CREATE DATABASE swimming_pool DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. **执行SQL脚本**：
```bash
mysql -u root -p swimming_pool < database/swimming_pool.sql
```

3. **修改后端配置文件** `backend/src/main/resources/application.yml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/swimming_pool?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: 你的数据库密码

server:
  port: 6666
  servlet:
    context-path: /api

jwt:
  secret: swimmingPoolSystemSecretKey2024LongEnoughForHS512
  expiration: 86400000 # 24小时
```

### 后端启动

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

后端服务将在 `http://localhost:6666` 启动，API 基础路径为 `/api`

### 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端服务将在 `http://localhost:3000` 启动

### 登录系统

访问 `http://localhost:3000`，使用以下账号登录：
- **用户名**：admin
- **密码**：admin123

## 核心功能说明

### 票务销售规则
- **次卡**（如10次卡、20次卡）：不可绑定会员
- **单次票**：不可绑定会员
- **月卡/季卡/年卡**：必须绑定会员

### 会员卡续费逻辑
- 如果会员已有会员卡且已过期：新卡从当前时间开始计时
- 如果会员已有会员卡且未过期：新卡从最后到期卡的结束时间+1天开始计时

### 积分管理规则
- 积分根据消费自动增长（每消费1元获得1积分）
- 积分不可手动修改
- 购买票务和报名课程都会自动增加积分

### 储物柜分配
- 分配时只需选择开锁方式（手环/二维码）和输入绑定码
- 释放时自动重置：开锁方式、绑定码、开始时间均为空，状态变为空闲

### 入场核销
- 支持会员卡和单次票两种入场方式
- 系统自动识别卡号类型
- 会员卡入场会显示对应的销售单编号

## API接口文档

### 认证接口
- `POST /api/auth/login` - 用户登录

### 会员管理
- `GET /api/member/page` - 分页查询会员
- `GET /api/member/search` - 搜索会员（支持会员编号、手机号、姓名）
- `GET /api/member/{id}/detail` - 获取会员详情（包含会员卡和消费记录）
- `POST /api/member` - 新增会员
- `PUT /api/member` - 更新会员
- `DELETE /api/member/{id}` - 删除会员

### 票务管理
- `GET /api/ticket-type/page` - 分页查询票务类型
- `POST /api/ticket-type` - 新增票务类型
- `PUT /api/ticket-type` - 更新票务类型
- `POST /api/ticket-sale` - 创建销售记录
- `GET /api/ticket-sale/page` - 分页查询销售记录（支持销售类型、时间范围筛选）
- `GET /api/promotion/page` - 分页查询促销活动

### 入场管理
- `POST /api/entry-record/entry` - 入场核销
- `POST /api/entry-record/exit/{id}` - 出场
- `GET /api/entry-record/page` - 分页查询入场记录
- `GET /api/entry-record/current-count` - 获取当前场内人数

### 储物柜管理
- `GET /api/locker/page` - 分页查询储物柜
- `POST /api/locker` - 新增储物柜
- `POST /api/locker/assign` - 分配储物柜
- `POST /api/locker/release/{id}` - 释放储物柜

### 课程管理
- `GET /api/coach/page` - 分页查询教练
- `GET /api/course/page` - 分页查询课程
- `POST /api/course-enrollment/enroll` - 课程报名（使用会员编号）
- `GET /api/course-enrollment/page` - 分页查询报名记录
- `POST /api/course-attendance/sign-in` - 签到

### 数据分析
- `GET /api/statistics/dashboard` - 获取仪表盘数据
- `GET /api/statistics/daily` - 获取日统计数据
- `GET /api/statistics/monthly` - 获取月统计数据
- `GET /api/statistics/yearly` - 获取年统计数据

## 开发规范

### 后端开发规范
- Controller层负责接收请求和返回响应
- Service层负责业务逻辑处理
- Mapper层负责数据库操作
- 使用MyBatis-Plus进行数据库操作
- 统一使用Result类返回结果
- 业务异常使用BusinessException（返回400状态码）
- 系统异常返回500状态码
- 使用@Transactional确保数据一致性
- 使用@Lazy解决循环依赖问题

### 前端开发规范
- 使用Vue 3 Composition API
- 使用Element Plus组件库
- API请求统一使用axios封装
- 路由使用Vue Router
- 状态管理使用Pinia
- 查询表单的下拉选择框使用`v-model.number`确保类型一致
- 错误处理：业务错误（400）由组件处理，系统错误（500）由拦截器统一处理

## 数据库设计

### 主要数据表
- `ticket_type` - 票务类型表
- `promotion` - 促销活动表
- `member` - 会员表
- `member_card` - 会员卡表
- `ticket_sale` - 票务销售记录表
- `entry_record` - 入场核销记录表
- `locker` - 储物柜表
- `coach` - 教练表
- `course` - 游泳课程表
- `course_enrollment` - 课程报名表
- `course_attendance` - 课时记录表
- `admin` - 管理员表
- `business_statistics` - 经营数据统计表

### 数据库特性
- 所有表都包含逻辑删除字段（deleted）
- 所有表都包含创建时间和更新时间字段
- 使用InnoDB引擎，支持事务
- 字符集使用utf8mb4，支持emoji等特殊字符

## 注意事项

1. **数据库配置**：修改 `application.yml` 中的数据库连接信息
2. **JWT密钥**：生产环境建议修改JWT密钥
3. **端口配置**：后端默认端口6666，前端默认端口3000
4. **密码存储**：系统使用明文密码存储，默认管理员密码为admin123
5. **跨域配置**：前端已配置代理，开发环境无需额外配置

## 常见问题

### 后端启动失败
- 检查数据库是否已创建并导入数据
- 检查数据库连接配置是否正确
- 检查端口6666是否被占用
- 检查JWT密钥长度是否足够（至少32字符）

### 前端启动失败
- 检查Node.js版本是否>=18（使用 `node -v` 查看）
- 如果版本过低，使用nvm切换版本：`nvm use 18` 或 `nvm use 20`
- 删除node_modules和package-lock.json后重新执行npm install
- 检查端口3000是否被占用

### 登录失败
- 确认数据库中有admin用户
- 默认密码为admin123（明文存储）
- 检查JWT配置是否正确

### 查询条件选择后不显示值
- 已修复：所有下拉选择框使用`v-model.number`确保类型一致
- 如果仍有问题，检查字段类型是否匹配

## 项目状态

✅ **项目已完成开发**，包含以下功能：
- ✅ 完整的后端API接口
- ✅ 完整的前端页面
- ✅ 登录认证功能
- ✅ 数据统计分析
- ✅ 业务功能完善
- ✅ 数据库结构优化
- ✅ 代码规范统一

系统已经可以投入使用，后续可以根据实际需求进行功能扩展和优化。

## 许可证

MIT License

## 作者

游泳馆管理系统开发团队
