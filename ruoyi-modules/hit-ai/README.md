# AI项目推荐模块（基于阿里云通义千问官方SDK）

## 📖 功能说明

本模块使用**阿里云通义千问官方DashScope SDK**，为用户提供基于自然语言的智能项目推荐服务。用户可以通过聊天的方式描述自己的兴趣和技能，AI会自动分析并推荐最匹配的项目。

## 🚀 核心功能

1. **智能对话**：用户用自然语言描述兴趣，AI理解并分析
2. **项目推荐**：根据用户兴趣推荐最匹配的项目
3. **匹配度评分**：为每个推荐的项目提供匹配度分数（0-100）
4. **推荐理由**：解释为什么推荐该项目
5. **实时交互**：流畅的聊天体验，快速响应

## 🔧 配置步骤

### 1. 获取通义千问API密钥

#### 方式一：通过阿里云控制台

1. 访问阿里云DashScope控制台：https://dashscope.console.aliyun.com/
2. 登录/注册阿里云账号
3. 点击右上角头像 → "API-KEY管理"
4. 点击"创建新的API-KEY"按钮
5. 复制生成的API Key（格式：`sk-xxxxxxxxxxxxxxxx`）

#### 方式二：通过Model Studio

1. 访问：https://bailian.console.aliyun.com/
2. 进入"API Key管理"
3. 创建或复制现有的API Key

### 2. 配置API密钥

已在 `application.yml` 中配置：

```yaml
dashscope:
  api-key: sk-c566c218cffb42bf9c9f0bf88b358ede
  model:
    name: qwen-turbo
    temperature: 0.7
    max-tokens: 2000
    top-p: 0.9
    enable-search: false
```

⚠️ **安全提示**：
- 生产环境建议使用环境变量：`${DASHSCOPE_API_KEY}`
- 不要将API Key提交到Git仓库

### 3. 模型选择

通义千问提供多个模型，可以根据需求选择：

| 模型名称 | 说明 | 适用场景 | 价格 |
|---------|------|---------|------|
| `qwen-turbo` | 快速响应 | 实时对话、简单推理（默认） | 低 |
| `qwen-plus` | 平衡性能 | 复杂对话、多步推理 | 中 |
| `qwen-max` | 最强性能 | 专业分析、复杂任务 | 高 |
| `qwen-max-longcontext` | 长文本 | 长文档理解 | 高 |

在 `application.yml` 中修改：

```yaml
dashscope:
  model:
    name: qwen-plus  # 修改为你想使用的模型
```

## 📡 API接口

### 1. AI项目推荐（POST）

**接口地址**：`/ai/chat/recommend`

**请求方法**：POST

**请求参数**：
```json
{
  "message": "我喜欢Java编程",
  "limit": 5,
  "onlyPublic": false
}
```

**参数说明**：
- `message` (必填)：用户的兴趣描述
- `limit` (可选)：推荐项目数量，默认5个
- `onlyPublic` (可选)：是否只推荐公开项目，默认false
- `userId` (可选)：用户ID，不传则从登录信息获取

**响应示例**：
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "success": true,
    "aiMessage": "根据您对'Java编程'的兴趣，我为您推荐以下3个项目：...",
    "recommendations": [
      {
        "project": {
          "projectId": 1,
          "projectName": "Java Web开发实战",
          "projectDescription": "基于Spring Boot的企业级Web应用开发",
          "projectCategory": "computer",
          "projectType": "practice",
          "difficultyLevel": 2
        },
        "reason": "该项目专注于Java后端开发，适合有Java基础的学习者",
        "matchScore": 95
      }
    ]
  }
}
```

### 2. 快速推荐（GET）

**接口地址**：`/ai/chat/quick-recommend`

**请求方法**：GET

**请求参数**：
- `interest` (必填)：兴趣描述
- `limit` (可选)：推荐数量，默认5
- `onlyPublic` (可选)：是否只推荐公开项目，默认false

**示例**：
```
GET /ai/chat/quick-recommend?interest=Python数据分析&limit=3&onlyPublic=true
```

### 3. 健康检查

**接口地址**：`/ai/chat/health`

**请求方法**：GET

**响应**：
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": "AI服务运行正常"
}
```

## 🎨 前端使用

### 路由配置

在路由配置中添加AI聊天页面：

```typescript
{
  path: '/ai/chat',
  component: () => import('@/views/hit-ai/chat.vue'),
  name: 'AiChat',
  meta: {
    title: 'AI项目助手',
    icon: 'ChatDotRound'
  }
}
```

### 菜单配置

在系统菜单管理中添加菜单项：
- 菜单名称：AI项目助手
- 路由地址：/ai/chat
- 组件路径：hit-ai/chat
- 权限标识：ai:chat:view（可选）

## 🔍 使用示例

### 后端调用示例

```java
@Autowired
private IAiChatService aiChatService;

public void testRecommend() {
    ChatMessageDto dto = new ChatMessageDto();
    dto.setMessage("我想做机器学习相关的项目");
    dto.setLimit(5);
    dto.setOnlyPublic(false);
    
    ChatResponseVo response = aiChatService.chat(dto);
    
    if (response.getSuccess()) {
        System.out.println("AI回复: " + response.getAiMessage());
        
        for (ProjectRecommendationVo rec : response.getRecommendations()) {
            System.out.println("推荐项目: " + rec.getProject().getProjectName());
            System.out.println("匹配度: " + rec.getMatchScore() + "%");
            System.out.println("推荐理由: " + rec.getReason());
        }
    }
}
```

### 前端调用示例

```typescript
import { recommendProjects } from '@/api/hit-ai'

// 发送推荐请求
const response = await recommendProjects({
  message: '我喜欢前端开发',
  limit: 5,
  onlyPublic: false
})

if (response.data?.success) {
  console.log('AI回复:', response.data.aiMessage)
  console.log('推荐项目:', response.data.recommendations)
}
```

## ⚙️ 高级配置

### 调整AI参数

在 `application.yml` 中可以调整AI模型的行为参数：

```yaml
dashscope:
  model:
    # 模型名称
    name: qwen-turbo
    # 温度参数，控制生成的随机性（0.0-2.0）
    # 值越低，输出越确定；值越高，输出越有创造性
    temperature: 0.7
    # 最大生成token数
    max-tokens: 2000
    # Top-p采样，控制生成多样性（0.0-1.0）
    top-p: 0.9
    # 是否启用搜索增强
    enable-search: false
```

### 参数说明

| 参数 | 范围 | 说明 | 推荐值 |
|------|------|------|--------|
| temperature | 0.0-2.0 | 随机性控制，越低越确定 | 0.7 |
| max-tokens | 1-6000 | 最大生成长度 | 2000 |
| top-p | 0.0-1.0 | 输出多样性 | 0.9 |
| enable-search | true/false | 联网搜索增强 | false |

### 自定义Prompt

如需修改AI的行为，可以在 `AiChatServiceImpl.buildPrompt()` 方法中调整提示词模板。

## 🐛 常见问题

### 1. API调用失败

**问题**：返回401或403错误

**解决**：
- 检查API Key是否正确配置
- 确认API Key是否有效（未过期、未删除）
- 检查账号余额是否充足
- 访问控制台查看API调用记录

### 2. 依赖下载失败

**问题**：Maven无法下载 `dashscope-sdk-java`

**解决**：
```bash
# 清理Maven缓存
mvn clean

# 使用阿里云镜像（已在pom.xml中配置）
# 或手动下载jar包放到本地仓库
```

### 3. 响应速度慢

**问题**：AI响应时间过长

**解决**：
- 更换为 `qwen-turbo` 模型（最快）
- 减少 `max-tokens` 参数值
- 减少推荐项目数量
- 检查网络连接

### 4. 推荐结果不准确

**问题**：AI推荐的项目不太相关

**解决**：
- 用户提供更详细的兴趣描述
- 调整 `temperature` 参数（降低可提高准确性）
- 优化Prompt模板，添加更多项目信息
- 使用更高级的模型（qwen-plus或qwen-max）

### 5. JSON解析失败

**问题**：AI返回的内容无法解析为JSON

**解决**：
- 在Prompt中强调"只返回JSON格式"
- 在 `parseAiResponse()` 方法中增强JSON提取逻辑
- 添加更多的异常处理
- 查看日志中的原始响应内容

## 💰 费用说明

### 计费方式

通义千问按**Token数量**计费：
- 1个汉字 ≈ 1-2个Token
- 1个英文单词 ≈ 1-2个Token

### 价格参考（截至2025年1月）

| 模型 | 输入价格 | 输出价格 |
|------|---------|---------|
| qwen-turbo | ¥0.3 / 1M tokens | ¥0.6 / 1M tokens |
| qwen-plus | ¥0.8 / 1M tokens | ¥2.0 / 1M tokens |
| qwen-max | ¥4.0 / 1M tokens | ¥12.0 / 1M tokens |

⚠️ 价格可能变动，请以官网为准。

### 成本优化建议

1. 使用 `qwen-turbo` 处理简单任务
2. 减少 `max-tokens` 限制
3. 优化Prompt，减少输入长度
4. 添加结果缓存（相同查询不重复调用）

## 📊 性能优化建议

1. **缓存策略**：对相同的查询结果进行缓存
2. **异步处理**：对于非实时场景，使用异步推荐
3. **批量推荐**：一次性获取多个推荐，减少API调用次数
4. **结果预加载**：预先生成常见兴趣的推荐结果

## 🔗 技术栈

- **AI SDK**：阿里云 DashScope Java SDK 2.16.7
- **AI模型**：通义千问 (qwen-turbo/plus/max)
- **后端框架**：Spring Boot 3.4.7
- **前端框架**：Vue 3 + TypeScript
- **UI组件**：Element Plus

## 📝 开发计划

- [ ] 支持多轮对话上下文
- [ ] 添加用户反馈机制
- [ ] 保存聊天历史记录
- [ ] 支持语音输入
- [ ] 推荐理由的详细解释
- [ ] 个性化推荐算法
- [ ] 流式输出支持

## 📞 技术支持

如有问题，请查看：
- **通义千问官方文档**：https://help.aliyun.com/zh/dashscope/
- **SDK GitHub仓库**：https://github.com/alibaba/dashscope-sdk-java
- **API价格说明**：https://help.aliyun.com/zh/dashscope/developer-reference/tongyi-thousand-questions-metering-and-billing

## 🎯 版本历史

- **v1.0.0** (2025-01-27)
  - 使用阿里云通义千问官方SDK
  - 支持基础的项目推荐功能
  - 提供完整的前后端实现

---

**SDK版本**：dashscope-sdk-java 2.16.7  
**更新时间**：2025-01-27  
**作者**：HIT项目团队
