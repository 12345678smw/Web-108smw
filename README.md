# 驰行汽车租赁管理系统

《Web架构技术》课程大作业 —— 基于 Spring Boot + MyBatis-Plus + MySQL + Redis 的汽车租赁管理系统，
包含 **前台租车网站** 与 **后台管理端**，前后台数据完全打通。

- 前台页面：AI 辅助生成的原生 HTML + CSS + JavaScript 静态页面，随 Spring Boot 一起启动，无需 Node 构建
- 后台管理：车辆、车型分类、轮播图、租赁订单、注册用户、车辆评价、操作日志、数据统计
- 仓库地址：<https://gitee.com/bushanxuexidexiaoshen/shenmingwei0108>

## 一、技术栈

| 层次 | 技术 |
| --- | --- |
| 开发语言 | Java 8+（编译目标 1.8，实测 JDK 17 运行） |
| 后端框架 | Spring Boot 2.7.18、Spring MVC |
| 持久层 | MyBatis 3.5、MyBatis-Plus 3.5.3.2（分页插件、BaseMapper、XML 关联查询） |
| 数据库 | MySQL 8/9（库名 `car_rental_db`，8 张表） |
| 缓存 | Redis（登录令牌、车辆详情、轮播图列表） |
| 接口文档 | springdoc-openapi 1.7.0（Swagger UI） |
| 其他 | Lombok、Hibernate Validator、AOP 操作日志、BCrypt 密码加密、HikariCP |
| 前端 | 原生 HTML5 + CSS3 + ES6（fetch 封装），响应式布局 |

## 二、功能清单

### 前台（AI 辅助生成的页面）

| 页面 | 功能 |
| --- | --- |
| 首页 `index.html` | 轮播图自动播放、车型分类筛选、热门车辆推荐、租期搜索 |
| 租车列表 `cars.html` | 关键词搜索、车型分类、价格区间、座位数与变速箱筛选、只看可租、排序、分页，筛选条件同步到地址栏（刷新不丢失） |
| 车辆详情 `car-detail.html` | 多图图集缩略图切换、车辆参数、租赁费用实时计算（租金小计 + 押金 = 合计）、评分分布与好评率、用户评价、同价位推荐、提交订单 |
| 登录注册 `login.html` | 登录 / 注册切换、表单校验、演示账号提示 |
| 我的订单 `my-orders.html` | 个人资料查看与修改、订单状态筛选、待支付倒计时、订单详情弹窗（费用明细 / 取还信息）、评价回显、支付、取消、还车后评价 |
| 404 页面 `error/404.html` | 访问不存在地址时的友好错误页，提供返回首页与去选车入口 |

### 后台管理 `admin/index.html`

- **数据概览**：用户数、车辆数、订单数、总营收、近 7 日订单趋势、车型占比、最新订单
- **车辆管理**：分页查询、新增、编辑、上下架（可租/已预定/租赁中/维护中）、删除、封面图上传、车辆图集维护（上传/填地址/删除）
- **车型分类**：新增、编辑、删除、排序、图标
- **轮播图管理**：新增、编辑、启用/禁用、排序、图片上传
- **订单管理**：分页查询、状态筛选、关键字搜索、订单详情、确认取车、确认还车、取消订单
- **用户管理**：分页查询、启用/禁用账号
- **评价管理**：评价分页、删除违规评价
- **操作日志**：AOP 自动记录的登录、下单、支付、取还车等关键操作日志

## 三、数据库设计（8 张表）

| 表名 | 说明 | 核心字段 |
| --- | --- | --- |
| `sys_user` | 用户表 | id、username、password（BCrypt）、nickname、phone、email、role（admin/user）、status |
| `banner` | 轮播图表 | id、title、image_url、link_url、sort、status |
| `car_category` | 车型分类表 | id、name、icon、sort |
| `car` | 车辆表 | id、category_id、car_name、brand、plate_number、cover_image、seats、gearbox、fuel_type、daily_price、deposit、status、rent_count |
| `car_image` | 车辆图集表 | id、car_id（车辆外键）、image_url、sort（展示顺序） |
| `rental_order` | 租赁订单表 | id、order_no、user_id、car_id、start_date、end_date、days、daily_price、total_amount、status、contact_name、contact_phone |
| `review` | 车辆评价表 | id、order_id（唯一）、user_id、car_id、rating、content |
| `operation_log` | 操作日志表 | id、user_id、username、module、operation、method、params、ip、create_time |

- 订单状态：`0 待支付 / 1 待取车 / 2 租赁中 / 3 已完成 / 4 已取消`
- 车辆状态：`1 可租 / 2 已预定 / 3 租赁中 / 4 维护中`
- 建库建表与种子数据脚本：[sql/car_rental_db.sql](sql/car_rental_db.sql)

## 四、项目结构

```
rent-108
├── pom.xml
├── sql/car_rental_db.sql                 # 建库、建表、初始化数据
└── src/main
    ├── java/com/rentcar
    │   ├── CarRentalApplication.java     # 启动类
    │   ├── annotation/OpLog.java         # 操作日志注解
    │   ├── aspect/OperationLogAspect.java# 日志切面
    │   ├── common/                       # Result、PageResult、全局异常、UserContext、缓存常量
    │   ├── config/                       # MyBatis-Plus、跨域拦截器、Swagger、Jackson、BCrypt
    │   ├── controller/                   # 前台接口 + admin 子包后台接口
    │   ├── dto/ vo/ entity/              # 参数校验对象、视图对象、数据库实体
    │   ├── mapper/                       # MyBatis-Plus Mapper
    │   └── service/                      # 业务层
    └── resources
        ├── application.yml
        ├── logback-spring.xml
        ├── mapper/*.xml                  # 关联查询、分页 SQL
        └── static/                       # 前台 + 后台静态页面（css/js/img）
```

## 五、启动步骤

1. 建库并导入数据（会重建 `car_rental_db`）

   ```bash
   mysql -uroot -p --default-character-set=utf8mb4 < sql/car_rental_db.sql
   ```

2. 修改 `src/main/resources/application.yml` 中的数据源账号密码（默认 `root/root`）与 Redis 地址（默认 `127.0.0.1:6379`）。

3. 启动 Redis 与 MySQL 服务后启动项目

   ```bash
   mvn spring-boot:run
   # 或 mvn clean package -DskipTests 后 java -jar target/car-rental-1.0.0.jar
   ```

4. 访问地址

   | 入口 | 地址 |
   | --- | --- |
   | 前台首页 | <http://localhost:8080/index.html> |
   | 管理后台 | <http://localhost:8080/admin/index.html> |
   | 接口文档 Swagger | <http://localhost:8080/swagger-ui.html> |
   | OpenAPI JSON | <http://localhost:8080/v3/api-docs> |

5. 演示账号（密码均为 `123456`）

   | 角色 | 账号 |
   | --- | --- |
   | 管理员 | `admin` |
   | 普通用户 | `zhangsan`、`lisi` |

## 六、主要接口

| 模块 | 方法 | 地址 | 说明 |
| --- | --- | --- | --- |
| 认证 | POST | `/api/auth/register` | 注册（`@Valid` 校验用户名/密码/手机号） |
| 认证 | POST | `/api/auth/login` | 登录，返回 Redis token |
| 认证 | POST | `/api/auth/logout` | 退出登录，删除 token |
| 门户 | GET | `/api/banners` | 轮播图列表（Redis 缓存） |
| 门户 | GET | `/api/categories` | 车型分类 |
| 门户 | GET | `/api/cars/page` | 车辆分页（关键词/分类/价格/座位/变速箱/只看可租/排序） |
| 门户 | GET | `/api/cars/hot` | 热门车辆 |
| 门户 | GET | `/api/cars/{id}` | 车辆详情（Redis 缓存，含评分） |
| 门户 | GET | `/api/cars/{id}/reviews` | 车辆评价列表 |
| 门户 | GET | `/api/cars/{id}/review-stats` | 车辆评分分布（5 星到 1 星数量） |
| 后台 | GET | `/api/admin/cars/{id}/images` | 车辆图集列表 |
| 后台 | POST | `/api/admin/cars/{id}/images` | 新增图集图片（参数 imageUrl） |
| 后台 | DELETE | `/api/admin/cars/{id}/images/{imageId}` | 删除图集图片 |
| 用户 | GET/PUT | `/api/user/profile` | 查看 / 修改个人资料 |
| 订单 | POST | `/api/user/orders` | 提交订单（租期、联系人校验，防日期冲突） |
| 订单 | GET | `/api/user/orders/page` | 我的订单分页 |
| 订单 | PUT | `/api/user/orders/{id}/pay` | 支付订单 |
| 订单 | PUT | `/api/user/orders/{id}/cancel` | 取消订单 |
| 评价 | POST | `/api/user/reviews` | 提交评价（仅已完成订单，一单一评） |
| 后台 | GET | `/api/admin/stats/overview` | 数据概览统计 |
| 后台 | GET | `/api/admin/cars/page` | 车辆分页（后台） |
| 后台 | POST/PUT/DELETE | `/api/admin/cars`、`/api/admin/cars/{id}`、`/api/admin/cars/{id}/status` | 车辆增删改与状态维护 |
| 后台 | GET/POST/PUT/DELETE | `/api/admin/categories`、`/api/admin/categories/{id}` | 车型分类管理 |
| 后台 | GET/POST/PUT/DELETE | `/api/admin/banners`、`/api/admin/banners/{id}` | 轮播图管理 |
| 后台 | GET | `/api/admin/orders/page` | 订单分页 |
| 后台 | PUT | `/api/admin/orders/{id}/pickup`、`/return`、`/cancel` | 取车 / 还车 / 取消 |
| 后台 | GET/PUT | `/api/admin/users/page`、`/api/admin/users/{id}/status` | 用户管理 |
| 后台 | GET/DELETE | `/api/admin/reviews/page`、`/api/admin/reviews/{id}` | 评价管理 |
| 后台 | GET | `/api/admin/logs/page` | 操作日志分页 |
| 后台 | POST | `/api/admin/upload` | 图片上传 |

统一返回结构：

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {},
  "timestamp": 1796971200000
}
```

登录成功后，后续请求在请求头携带 `token`；后台接口还要求账号角色为 `admin`。

## 七、关键实现说明

- **统一返回与分页**：`Result<T>`、`PageResult<T>` 统一包装所有接口返回值。
- **参数校验**：DTO / 实体上使用 `@NotBlank`、`@NotNull`、`@Pattern`、`@FutureOrPresent`、`@Min/@Max` 等注解，配合 `@Valid` 生效。
- **全局异常**：`GlobalExceptionHandler` 统一处理参数校验失败、业务异常、请求方式错误与系统异常，并写日志。
- **日志记录**：`logback-spring.xml` 输出控制台与 `logs/car-rental.log`；`@OpLog` + AOP 将关键业务操作写入 `operation_log` 表。
- **Redis**：登录令牌 `rc:token:{token}`（JSON 用户信息，120 分钟滑动续期）、车辆详情 `rc:car:detail:{id}`（30 分钟，订单/评价变更时主动失效）、轮播图 `rc:banner:list`。
- **跨域**：`WebMvcConfig` 统一配置 CORS，允许前后端分离部署时跨域访问。
- **登录拦截**：`LoginInterceptor` 拦截 `/api/admin/**`、`/api/user/**`，解析 token 写入 `UserContext`（ThreadLocal），后台接口校验管理员角色。
- **数据一致性**：下单/取车/还车/取消同步维护车辆状态与租赁次数，并清理车辆详情缓存，保证前后台看到的数据一致。
- **定时任务**：`OrderTimeoutTask` 每 5 分钟扫描待支付订单，超过 30 分钟未支付自动取消并释放车辆（释放前校验该车是否仍有进行中订单），与前台倒计时规则一致。
- **订单防冲突**：下单时校验同一车辆在所选租期内是否已有进行中的订单，避免重复预订。
- **上传校验**：图片上传同时校验扩展名、`Content-Type` 与文件大小（≤2MB），前后端各校验一次。
- **页面 SEO**：关键页面补充 `description`、`keywords`、Open Graph 标签，个人中心与登录页设置 `noindex`，并提供 `robots.txt`。
- **响应式**：列表筛选、详情图集、订单卡片均提供窄屏（≤640/720px）布局适配。

## 八、常见问题

1. **数据库连接失败**：确认 MySQL 已启动，`application.yml` 中用户名密码与本机一致。
2. **登录提示 Redis 连接失败**：启动 Redis 服务（默认 `127.0.0.1:6379`，无密码）。
3. **8080 端口占用**：修改 `application.yml` 中 `server.port`。
4. **中文乱码**：导入 SQL 时加 `--default-character-set=utf8mb4`。

## 九、图片来源与许可

系统内车辆封面、车辆详情图集与首页轮播图均取自 Wikimedia Commons 的实拍照片，许可为 CC0 / 公有领域 / CC BY / CC BY-SA，可免费用于学习与展示。每辆车配 3 张图（`carN.jpg` 为封面，`carN_2.jpg`、`carN_3.jpg` 为详情页图集补充图）。
图片文件位于 `src/main/resources/static/img/cars`、`src/main/resources/static/img/banners`，已按页面比例裁剪压缩（车辆 1280×800，轮播 1920×600）。

| 图片文件 | 对应内容 | 原始文件（Wikimedia Commons） | 作者 | 许可 |
| --- | --- | --- | --- | --- |
| car1.jpg | 大众朗逸（Lavida III facelift） | [Volkswagen Lavida III facelift 001.jpg](https://commons.wikimedia.org/wiki/File:Volkswagen_Lavida_III_facelift_001.jpg) | JustAnotherCarDesigner | CC0 |
| car2.jpg | 2023 款本田 CR-V EX-L AWD | [2023 Honda CR-V EX-L AWD, front right, 11-13-2022.jpg](https://commons.wikimedia.org/wiki/File:2023_Honda_CR-V_EX-L_AWD,_front_right,_11-13-2022.jpg) | MercurySable99 | CC BY-SA 4.0 |
| car3.jpg | 别克 GL8 ES | [BUICK GL8 ES (124).jpg](https://commons.wikimedia.org/wiki/File:BUICK_GL8_ES_(124).jpg) | Dinkun Chen | CC BY-SA 4.0 |
| car4.jpg | 特斯拉 Model 3（2024 款） | [2024 Tesla Model 3.jpg](https://commons.wikimedia.org/wiki/File:2024_Tesla_Model_3.jpg) | Lcaa9 | CC BY 4.0 |
| car5.jpg | 比亚迪 汉 EV | [BYD Han EV 009.jpg](https://commons.wikimedia.org/wiki/File:BYD_Han_EV_009.jpg) | Jengtingchen | CC BY-SA 4.0 |
| car6.jpg | 丰田凯美瑞（XV70） | [Toyota Camry (XV70) IMG 9081.jpg](https://commons.wikimedia.org/wiki/File:Toyota_Camry_(XV70)_IMG_9081.jpg) | Alexander-93 | CC BY-SA 4.0 |
| car7.jpg | 宝马 430i 敞篷（G23 M Sport） | [2022 BMW 4-Series 430i Convertible M Sport.jpg](https://commons.wikimedia.org/wiki/File:2022_BMW_4-Series_430i_Convertible_M_Sport.jpg) | Chanokchon | CC BY-SA 4.0 |
| car8.jpg | 理想 L7 | [Li Auto L7 001.jpg](https://commons.wikimedia.org/wiki/File:Li_Auto_L7_001.jpg) | JustAnotherCarDesigner | CC BY-SA 4.0 |
| car1_2.jpg | 大众朗逸（前脸） | [2018 SAIC-Volkswagen Lavida (front).jpg](https://commons.wikimedia.org/wiki/File:2018_SAIC-Volkswagen_Lavida_(front).jpg) | User3204 | CC BY-SA 4.0 |
| car1_3.jpg | 大众朗逸（车尾） | [VOLKSWAGEN LAVIDA QIHANG (3).jpg](https://commons.wikimedia.org/wiki/File:VOLKSWAGEN_LAVIDA_QIHANG_(VOLKSWAGEN_LAVIDA_SECOND_GENERATION)_(3).jpg) | Dinkun Chen | CC BY-SA 4.0 |
| car2_2.jpg | 2023 款本田 CR-V（车尾） | [2023 Honda CR-V EX-L AWD, rear right, 11-13-2022.jpg](https://commons.wikimedia.org/wiki/File:2023_Honda_CR-V_EX-L_AWD,_rear_right,_11-13-2022.jpg) | MercurySable99 | CC BY-SA 4.0 |
| car2_3.jpg | 本田 CR-V 第六代（前脸） | [Honda CR-V (6th generation) e-PHEV Auto Zuerich 2023 1X7A1066.jpg](https://commons.wikimedia.org/wiki/File:Honda_CR-V_(6th_generation)_e-PHEV_Auto_Zuerich_2023_1X7A1066.jpg) | Alexander-93 | CC BY-SA 4.0 |
| car3_2.jpg | 别克 GL8 ES（车头侧面） | [BUICK GL8 ES (155).jpg](https://commons.wikimedia.org/wiki/File:BUICK_GL8_ES_(155).jpg) | Dinkun Chen | CC BY-SA 4.0 |
| car3_3.jpg | 别克 GL8（车头正面） | [Buick GL8 II IMG02.jpg](https://commons.wikimedia.org/wiki/File:Buick_GL8_II_IMG02.jpg) | Jackyabbri | CC BY-SA 4.0 |
| car4_2.jpg | 特斯拉 Model 3（红色车身） | [Tesla Model 3 (2023) Autofrühling Ulm IMG 9282.jpg](https://commons.wikimedia.org/wiki/File:Tesla_Model_3_(2023)_Autofr%C3%BChling_Ulm_IMG_9282.jpg) | Alexander-93 | CC BY-SA 4.0 |
| car4_3.jpg | 2024 款特斯拉 Model 3（白色） | [2024 Tesla Model 3 (29833).jpg](https://commons.wikimedia.org/wiki/File:2024_Tesla_Model_3_(29833).jpg) | Calreyn88 | CC BY-SA 4.0 |
| car5_2.jpg | 比亚迪汉 EV（车尾） | [BYD Han EV 008.jpg](https://commons.wikimedia.org/wiki/File:BYD_Han_EV_008.jpg) | Jengtingchen | CC BY-SA 4.0 |
| car5_3.jpg | 比亚迪汉 EV（白色车身） | [BYD Han EV 20210214.jpg](https://commons.wikimedia.org/wiki/File:BYD_Han_EV_20210214.jpg) | Evnerd | CC BY-SA 4.0 |
| car6_2.jpg | 丰田凯美瑞 XV70（车尾） | [TOYOTA CAMRY (XV70) China (155).jpg](https://commons.wikimedia.org/wiki/File:TOYOTA_CAMRY_(XV70)_China_(155).jpg) | Dinkun Chen | CC BY-SA 4.0 |
| car6_3.jpg | 丰田凯美瑞 XV70（前脸） | [TOYOTA CAMRY (XV70) China (146).jpg](https://commons.wikimedia.org/wiki/File:TOYOTA_CAMRY_(XV70)_China_(146).jpg) | Dinkun Chen | CC BY-SA 4.0 |
| car7_2.jpg | 宝马 430i 敞篷（车尾） | [2022 BMW 430i xDrive Convertible in Alpine White, rear left.jpg](https://commons.wikimedia.org/wiki/File:2022_BMW_430i_xDrive_Convertible_in_Alpine_White,_rear_left.jpg) | Mr.choppers | CC BY-SA 3.0 |
| car7_3.jpg | 宝马 430i 敞篷（前脸） | [18 BMW 430i Convertible Base (1).jpg](https://commons.wikimedia.org/wiki/File:18_BMW_430i_Convertible_Base_(1).jpg) | HJUdall | CC0 |
| car8_2.jpg | 理想 L7（车尾） | [Li Auto L7 002.jpg](https://commons.wikimedia.org/wiki/File:Li_Auto_L7_002.jpg) | JustAnotherCarDesigner | CC BY-SA 4.0 |
| car8_3.jpg | 理想 L7（浅蓝色车身） | [Li Auto L7 006.jpg](https://commons.wikimedia.org/wiki/File:Li_Auto_L7_006.jpg) | JustAnotherCarDesigner | CC BY-SA 4.0 |
| banner1.jpg | 自驾出行（山区公路日落实拍） | [Driving Going-to-the-Sun Road at Sunset (50047388238).jpg](https://commons.wikimedia.org/wiki/File:Driving_Going-to-the-Sun_Road_at_Sunset_(50047388238).jpg) | GlacierNPS | Public domain |
| banner2.jpg | 租赁车辆实拍 | [Rental Car (873153243).jpg](https://commons.wikimedia.org/wiki/File:Rental_Car_(873153243).jpg) | Matt Davis | CC BY-SA 2.0 |
| banner3.jpg | 机场租车停车场 | [Aeroporto di Firenze - Parking lot for rental cars.jpg](https://commons.wikimedia.org/wiki/File:Aeroporto_di_Firenze_-_Parking_lot_for_rental_cars.jpg) | User:Mattes | Public domain |

