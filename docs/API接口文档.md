# 西安文旅应用API接口文档

## 后端 API（/api）

### 认证模块（/auth）
- POST /auth/register    → 用户注册
- POST /auth/login       → 用户登录
- POST /auth/logout      → 用户登出
- GET  /auth/userinfo    → 获取用户信息

### 景区模块（/attractions）
- GET  /attractions/hot                  → 热门景点列表
- GET  /attractions/hot/{id}            → 热门景点详情
- GET  /attractions/all                  → 所有景点列表
- GET  /attractions/all/district         → 按区县查询景点
- GET  /attractions/all/search           → 按名称查询景点
- GET  /attractions/all/{id}             → 景点详情
- GET  /attractions/all/hot/traffic      → 热门景点人流状态
- GET  /attractions/all/traffic/{id}     → 景点人流状态
- GET  /attractions/all/traffic/district → 按区县查询景点人流状态
- GET  /attractions/all/traffic/search   → 按名称查询景点人流状态
- GET  /attractions/all/with-traffic/district → 综合查询：按区县获取景点信息和人流状态
- GET  /attractions/all/with-traffic/search   → 综合查询：按名称获取景点信息和人流状态

### 游玩助手模块
- POST /itinerary/generate → 智能行程生成
- POST /itinerary/modify   → 修改行程
- GET  /weather/full       → 天气查询
- GET  /facilities/nearby  → 附近设施（卫生间/停车场/医院）

### 反馈模块（/feedback）
- POST /feedback            → 提交反馈（建议/吐槽）
- GET  /feedback            → 获取所有反馈
- GET  /feedback/type/{type} → 按类型获取反馈
- DELETE /feedback/{id}     → 删除反馈

### 社区模块（/community）
- GET  /community/posts        → 帖子列表
- POST /community/posts        → 发布帖子
- GET  /community/posts/{id}   → 帖子详情
- POST /community/posts/{id}/like    → 点赞
- DELETE /community/posts/{id}/like → 取消点赞
- GET  /community/posts/{id}/like    → 检查是否点赞
- POST /community/posts/{id}/comments → 评论
- GET  /community/posts/{id}/comments → 获取评论
- POST /community/posts/{id}/collect → 收藏
- DELETE /community/posts/{id}/collect → 取消收藏
- GET  /community/posts/{id}/collect → 检查是否收藏
- GET  /community/posts/collected → 获取收藏的帖子
- POST /community/posts/optimize → AI优化贴文

### 健康检查
- GET  /health → 健康检查