# 基于SpringBoot+Vue的宠物领养管理系统（二）

**项目编号** `A-120`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-120，基于SpringBoot+Vue的宠物领养管理系统（二）」。具体材料以回复为准。

## 项目简介

本系统是一个基于SpringBoot+Vue3的宠物领养管理平台，旨在为宠物领养提供一站式在线管理服务。系统分为前台（普通用户）和后台（管理员）两大部分，支持宠物信息管理、领养申请与审核、用户管理、资讯公告与评论等核心功能模块。

为管理员提供宠物、用户、角色、领养、菜单、文章等后台管理能力，保证基础数据可维护、业务记录可追溯。

#### 适用角色

- **管理员**　系统管理，拥有所有管理功能权限。
- **普通用户**　浏览宠物信息、提交领养申请、发表评论等。

#### 核心功能

**注册与登录**

- **用户注册**　用户名、密码、确认密码、手机号、邮箱。
- **用户登录**　用户名+密码登录，区分管理员和普通用户角色。
- 登录/注册页面样式优化，专业商业化风格。

**个人信息管理**

修改个人信息（昵称、手机号、邮箱、个人简介等）。上传/更换头像（图片上传组件），头像同步在右上角显示。

**菜单管理**

菜单根据角色权限动态获取。隐藏菜单管理和分配菜单中的"菜单管理"选项。

**宠物管理（管理员）**

- **新增宠物**　品种、名称、年龄、性别、健康状况、照片（图片上传）、描述、领养状态。
- 按品种、年龄、领养状态精准检索与模糊查询。

**领养申请（普通用户）**

上传个人资质材料（图片上传组件）。填写领养理由、家庭环境描述等。查看我的领养申请记录及状态。

**领养审核（管理员）**

系统自动记录审核流程与结果。通过后自动更新宠物领养状态。

发布/编辑/删除动态（支持图片上传）。

普通用户可对动态、文章发表评论。

- **状态驱动**　6 个字段使用枚举值表达业务状态（如 user.role_id、user.status、menu.visible），状态流转在服务层集中处理，前端只做展示。

- **界面采用经典后台三栏结构**　顶部栏（系统名称 + 当前用户 + 退出） + 左侧菜单（按模块折叠） + 右侧内容区（路由视图）。菜单项与路由表一一对应，登录后按角色加载。

- **展示列**　宠物名称 / 品种 / 类别: 猫/狗/兔/其他 / 年龄（月） / 性别: 公/母 / 健康状况 / 宠物照片URL / 宠物描述。

- **展示列**　申请人ID / 宠物ID / 领养理由 / 家庭环境描述 / 资质材料图片URL / 状态: 0=待审核, 1=通过, 2=驳回 / 审核意见 / 审核人ID。

- **展示列**　文章标题 / 文章内容 / 封面图URL / 作者ID（用户ID） / 浏览量 / 创建时间 / 更新时间。

- **布局**　管理端固定侧边栏 + 自适应内容区。小程序单列纵向滚动，底部 tabBar 不超过 5 项。

- **越权防护**　查询与修改操作均带当前登录用户 ID 作为条件，防止通过改 URL 参数访问他人数据。

**性能优化**

- **分页查询**　列表接口统一使用分页参数（pageNum / pageSize），数据库层 LIMIT，避免全表返回。
- **索引**　主键与常用查询字段（如 role、user、menu）建立索引，11 张表带显式索引定义。
- **静态资源**　图片统一存放于 uploads / static 目录，由服务端直接返回，避免重复读写数据库。

#### 系统设计

请求自上而下穿过各层，返回值再自下而上封装。跨域、登录态校验等横切逻辑放在拦截器 / 中间件中统一处理，避免在每个接口里重复编写。

## 界面截图

[![演示视频 00:32](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-120/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-120/01.jpg)
[![演示视频 00:48](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-120/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-120/02.jpg)

[![演示视频 01:05](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-120/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-120/03.jpg)
[![演示视频 01:20](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-120/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-120/04.jpg)

[![演示视频 01:36](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-120/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-120/05.jpg)
[![演示视频 02:24](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-120/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-120/06.jpg)

[![演示视频 02:41](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-120/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-120/07.jpg)
[![项目界面 8](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-120/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-120/08.jpg)

[![项目界面 9](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-120/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-120/09.jpg)
[![项目界面 10](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-120/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-120/10.jpg)

图片来自项目原始截图、演示视频截帧。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-120」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
