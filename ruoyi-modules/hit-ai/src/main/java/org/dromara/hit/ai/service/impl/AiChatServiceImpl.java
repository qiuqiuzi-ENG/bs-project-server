package org.dromara.hit.ai.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.hit.ai.config.DashScopeConfig;
import org.dromara.hit.ai.domain.AiChatMessage;
import org.dromara.hit.ai.domain.AiChatSession;
import org.dromara.hit.ai.domain.dto.ChatMessageDto;
import org.dromara.hit.ai.domain.dto.ProjectRecommendation;
import org.dromara.hit.ai.domain.vo.*;
import org.dromara.hit.ai.mapper.AiChatMessageMapper;
import org.dromara.hit.ai.mapper.AiChatSessionMapper;
import org.dromara.hit.ai.service.IAiChatService;
import org.dromara.hit.project.domain.bo.HitProjectBo;
import org.dromara.hit.project.domain.vo.HitProjectVo;
import org.dromara.hit.project.service.IHitProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * AI聊天服务实现（使用阿里云通义千问官方SDK）
 *
 * @author HIT
 * @date 2025-01-27
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatServiceImpl implements IAiChatService {

    private final DashScopeConfig dashScopeConfig;
    private final IHitProjectService projectService;
    private final AiChatSessionMapper sessionMapper;
    private final AiChatMessageMapper messageMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatResponseVo chat(ChatMessageDto chatMessageDto) {
        try {
            // 获取用户ID
            Long userId = chatMessageDto.getUserId();
            if (userId == null) {
                try {
                    userId = LoginHelper.getUserId();
                } catch (Exception e) {
                    log.warn("获取登录用户ID失败，使用游客模式");
                }
            }

            // 获取或创建会话
            Long sessionId = chatMessageDto.getSessionId();
            if (sessionId == null) {
                // 创建新会话
                AiChatSessionVo session = createSession(userId);
                sessionId = session.getSessionId();
            }

            // 保存用户消息
            saveUserMessage(sessionId, chatMessageDto.getMessage());

            // 加载历史消息（最近5-10条，用于上下文）
            List<AiChatMessage> historyMessages = loadRecentHistory(sessionId, 10);
            
            // 判断是否应该强制推荐（减少对话轮次）
            boolean shouldForceRecommend = shouldForceRecommend(historyMessages, chatMessageDto.getMessage());

            // 多轮对话：构建完整上下文并调用AI
            ChatResponseVo response = chatWithContext(
                chatMessageDto.getMessage(),
                historyMessages,
                chatMessageDto.getOnlyPublic(),
                shouldForceRecommend
            );

            // 设置会话ID
            response.setSessionId(sessionId);

            // 保存AI回复消息
            saveAiMessage(sessionId, response.getAiMessage(), response.getRecommendations());

            // 更新会话标题（如果是第一条消息）
            updateSessionTitle(sessionId, chatMessageDto.getMessage());

            return response;

        } catch (Exception e) {
            log.error("AI聊天处理失败", e);
            ChatResponseVo errorResponse = new ChatResponseVo();
            errorResponse.setSuccess(false);
            errorResponse.setErrorMessage("AI服务暂时不可用，请稍后重试");
            errorResponse.setAiMessage("抱歉，我现在无法为您服务，请稍后重试。");
            return errorResponse;
        }
    }

    @Override
    public ChatResponseVo recommendProjects(String userInterest, Boolean onlyPublic) {
        ChatResponseVo response = new ChatResponseVo();

        try {
            // 1. 查询可用的项目列表
            List<HitProjectVo> availableProjects = getAvailableProjects(onlyPublic);

            if (CollUtil.isEmpty(availableProjects)) {
                response.setSuccess(true);
                response.setAiMessage("抱歉，当前没有可推荐的项目。");
                response.setRecommendations(new ArrayList<>());
                return response;
            }

            // 2. 构建项目信息字符串
            String projectsInfo = buildProjectsInfo(availableProjects);

            // 3. 构建Prompt（不限制数量）
            String promptText = buildPrompt(userInterest, projectsInfo);

            // 4. 调用通义千问获取推荐
            String aiResponse = callQwenModel(promptText);

            // 5. 解析AI响应
            List<ProjectRecommendation> recommendations = parseAiResponse(aiResponse);

            // 6. 组装完整的项目信息
            List<ProjectRecommendationVo> recommendationVos = buildRecommendationVos(
                recommendations,
                availableProjects
            );

            // 7. 生成友好的回复消息
            String aiMessage = buildAiMessage(userInterest, recommendationVos);

            response.setSuccess(true);
            response.setAiMessage(aiMessage);
            response.setRecommendations(recommendationVos);

        } catch (Exception e) {
            log.error("项目推荐失败", e);
            response.setSuccess(false);
            response.setErrorMessage("推荐服务异常：" + e.getMessage());
            response.setAiMessage("抱歉，推荐服务出现异常，请稍后重试。");
            response.setRecommendations(new ArrayList<>());
        }

        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiChatSessionVo createSession(Long userId) {
        AiChatSession session = new AiChatSession();
        session.setUserId(userId);
        session.setSessionTitle("新对话");  // 默认标题，后续会更新
        sessionMapper.insert(session);
        
        // 手动转换为VO
        AiChatSessionVo vo = new AiChatSessionVo();
        vo.setSessionId(session.getSessionId());
        vo.setUserId(session.getUserId());
        vo.setSessionTitle(session.getSessionTitle());
        vo.setCreateTime(session.getCreateTime());
        vo.setUpdateTime(session.getUpdateTime());
        vo.setRemark(session.getRemark());
        
        return vo;
    }

    @Override
    public List<AiChatSessionVo> getSessionList(Long userId) {
        LambdaQueryWrapper<AiChatSession> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(AiChatSession::getUserId, userId)
               .orderByDesc(AiChatSession::getUpdateTime);
        
        List<AiChatSession> sessions = sessionMapper.selectList(wrapper);
        
        // 手动转换为VO列表
        return sessions.stream().map(session -> {
            AiChatSessionVo vo = new AiChatSessionVo();
            vo.setSessionId(session.getSessionId());
            vo.setUserId(session.getUserId());
            vo.setSessionTitle(session.getSessionTitle());
            vo.setCreateTime(session.getCreateTime());
            vo.setUpdateTime(session.getUpdateTime());
            vo.setRemark(session.getRemark());
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public ChatHistoryVo getSessionDetail(Long sessionId) {
        ChatHistoryVo history = new ChatHistoryVo();

        // 获取会话信息
        AiChatSession session = sessionMapper.selectById(sessionId);
        if (session == null) {
            log.warn("会话不存在: {}", sessionId);
            return history;
        }
        
        // 手动转换会话为VO
        AiChatSessionVo sessionVo = new AiChatSessionVo();
        sessionVo.setSessionId(session.getSessionId());
        sessionVo.setUserId(session.getUserId());
        sessionVo.setSessionTitle(session.getSessionTitle());
        sessionVo.setCreateTime(session.getCreateTime());
        sessionVo.setUpdateTime(session.getUpdateTime());
        sessionVo.setRemark(session.getRemark());
        history.setSession(sessionVo);

        // 获取消息列表
        LambdaQueryWrapper<AiChatMessage> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(AiChatMessage::getSessionId, sessionId)
               .orderByAsc(AiChatMessage::getCreateTime);
        
        List<AiChatMessage> messages = messageMapper.selectList(wrapper);
        
        // 手动转换消息为VO列表
        List<AiChatMessageVo> messageVos = messages.stream().map(msg -> {
            AiChatMessageVo vo = new AiChatMessageVo();
            vo.setMessageId(msg.getMessageId());
            vo.setSessionId(msg.getSessionId());
            vo.setMessageType(msg.getMessageType());
            vo.setMessageContent(msg.getMessageContent());
            vo.setRecommendationsJson(msg.getRecommendationsJson());
            vo.setCreateTime(msg.getCreateTime());
            
            // 解析推荐项目JSON
            if (StrUtil.isNotBlank(msg.getRecommendationsJson())) {
                try {
                    List<ProjectRecommendationVo> recs = JSON.parseArray(
                        msg.getRecommendationsJson(), 
                        ProjectRecommendationVo.class
                    );
                    vo.setRecommendations(recs);
                } catch (Exception e) {
                    log.error("解析推荐项目JSON失败", e);
                }
            }
            
            return vo;
        }).collect(Collectors.toList());

        history.setMessages(messageVos);
        return history;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteSession(Long sessionId) {
        // 删除会话（软删除）
        int result = sessionMapper.deleteById(sessionId);
        
        // 删除会话的所有消息（软删除）
        LambdaQueryWrapper<AiChatMessage> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(AiChatMessage::getSessionId, sessionId);
        messageMapper.delete(wrapper);
        
        return result > 0;
    }

    /**
     * 加载最近的历史消息（用于构建上下文）
     */
    private List<AiChatMessage> loadRecentHistory(Long sessionId, int limit) {
        LambdaQueryWrapper<AiChatMessage> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(AiChatMessage::getSessionId, sessionId)
               .orderByDesc(AiChatMessage::getCreateTime)
               .last("LIMIT " + limit);
        
        List<AiChatMessage> messages = messageMapper.selectList(wrapper);
        // 反转列表，使消息按时间正序排列
        java.util.Collections.reverse(messages);
        return messages;
    }

    /**
     * 判断是否应该强制推荐（减少对话轮次）
     */
    private boolean shouldForceRecommend(List<AiChatMessage> historyMessages, String currentMessage) {
        // 统计用户发言次数（不包括当前消息）
        long userMessageCount = historyMessages.stream()
            .filter(msg -> "user".equals(msg.getMessageType()))
            .count();
        
        // 规则1: 用户已经发言2次或以上，强制推荐
        if (userMessageCount >= 2) {
            log.info("用户已发言{}次，强制触发推荐", userMessageCount);
            return true;
        }
        
        // 规则2: 用户首次发言但消息很详细（>30字），直接推荐
        if (userMessageCount == 0 && currentMessage.length() > 30) {
            log.info("用户首次发言且内容详细（{}字），强制触发推荐", currentMessage.length());
            return true;
        }
        
        return false;
    }

    /**
     * 多轮对话：带上下文的聊天
     */
    private ChatResponseVo chatWithContext(String userMessage, List<AiChatMessage> historyMessages, 
                                          Boolean onlyPublic, boolean forceRecommend) {
        try {
            // 1. 构建System Prompt（定义AI助手角色）
            String systemPrompt = buildSmartSystemPrompt();

            // 2. 构建对话历史
            List<Message> messages = new ArrayList<>();
            messages.add(Message.builder()
                .role(Role.SYSTEM.getValue())
                .content(systemPrompt)
                .build());

            // 3. 添加历史消息（最近5-10条，不包含当前消息）
            for (AiChatMessage msg : historyMessages) {
                String role = "user".equals(msg.getMessageType()) ? Role.USER.getValue() : Role.ASSISTANT.getValue();
                // 只添加消息内容，不添加推荐JSON（节省Token）
                messages.add(Message.builder()
                    .role(role)
                    .content(msg.getMessageContent())
                    .build());
            }

            // 4. 添加当前用户消息
            messages.add(Message.builder()
                .role(Role.USER.getValue())
                .content(userMessage)
                .build());

            // 5. 调用通义千问（多轮对话模式）
            String aiResponse = callQwenWithContext(messages);

            // 6. 意图识别：判断是否需要推荐项目
            boolean shouldRecommend = forceRecommend || analyzeIntent(aiResponse, userMessage);
            
            // 如果强制推荐但AI没有添加标记，自动添加
            if (forceRecommend && !aiResponse.contains("[RECOMMEND]")) {
                log.info("强制推荐模式，自动添加推荐标记");
                aiResponse = "[RECOMMEND]" + aiResponse;
                shouldRecommend = true;
            }

            ChatResponseVo response = new ChatResponseVo();
            response.setSuccess(true);

            if (shouldRecommend) {
                // 需要推荐项目
                // 移除[RECOMMEND]标记
                String cleanResponse = aiResponse.replace("[RECOMMEND]", "").trim();
                response.setAiMessage(cleanResponse);

                // 执行项目推荐
                List<HitProjectVo> availableProjects = getAvailableProjects(onlyPublic);
                if (CollUtil.isNotEmpty(availableProjects)) {
                    // 从历史对话中提取用户偏好
                    String userPreferences = extractUserPreferences(historyMessages, userMessage);
                    List<ProjectRecommendationVo> recommendations = smartRecommend(userPreferences, availableProjects);
                    response.setRecommendations(recommendations);
                } else {
                    response.setRecommendations(new ArrayList<>());
                }
            } else {
                // 纯对话，不推荐项目
                response.setAiMessage(aiResponse);
                response.setRecommendations(new ArrayList<>());
            }

            return response;

        } catch (Exception e) {
            log.error("多轮对话处理失败", e);
            ChatResponseVo errorResponse = new ChatResponseVo();
            errorResponse.setSuccess(false);
            errorResponse.setErrorMessage("AI服务异常");
            errorResponse.setAiMessage("抱歉，服务出现异常，请稍后重试。");
            errorResponse.setRecommendations(new ArrayList<>());
            return errorResponse;
        }
    }

    /**
     * 构建智能System Prompt
     */
    private String buildSmartSystemPrompt() {
        return """
            你是一个大学生科研项目推荐助手，名字叫"AI项目助手"。你的任务是快速理解用户需求并推荐项目。
            
            【核心原则】
            1. **快速推荐，减少追问**：用户通常希望快速看到推荐结果，不要过度追问
            2. **宽泛推荐优于精准追问**：即使信息不完整，也可以给出多样化的推荐
            3. **追问不超过1次**：如果用户描述过于简单，最多追问1次即推荐
            
            【对话策略】
            1. 用户提供任何明确信息时，**优先推荐**：
               - 提到具体领域（如"人工智能"、"Web开发"）→ 直接推荐
               - 提到技能（如"会Python"）→ 直接推荐
               - 提到需求（如"想参加竞赛"）→ 直接推荐
            
            2. 只在用户描述**极其模糊**时追问1次：
               - 用户只说"推荐项目"、"有什么项目"等非常笼统的话
               - 追问要简洁：一句话问清1-2个关键点
               - 例如："你对哪个方向感兴趣？比如人工智能、Web开发还是硬件设计？"
            
            3. 何时推荐项目（在回复开头加 [RECOMMEND]）：
               - 用户明确要求推荐
               - 用户提供了任何具体信息（领域/技能/需求）
               - 已经追问过1次
               - 用户第2次回复
            
            【对话风格】
            - 友好、热情、积极
            - 回复简短（1-2句话）
            - 不要显得犹豫或过于谨慎
            - 使用emoji增加亲和力
            
            【重要】
            - 决定推荐时，必须在回复开头添加 [RECOMMEND] 标记
            - 不要说"我需要更多信息"，而是说"我来为你推荐一些项目"
            - 宁可推荐宽泛一些，也不要让用户等太久
            
            【示例】
            ❌ 错误示例（过度追问）：
            用户："我对AI感兴趣"
            AI："你对AI的哪个方向感兴趣？你的编程水平如何？想参加竞赛还是科研？"
            
            ✅ 正确示例（快速推荐）：
            用户："我对AI感兴趣"
            AI："[RECOMMEND]太好了！AI是个热门方向。我为你推荐一些AI相关的项目，涵盖计算机视觉、NLP等多个方向..."
            
            ✅ 正确示例（简洁追问）：
            用户："推荐个项目"
            AI："好的！你对哪个方向感兴趣呢？比如人工智能、Web开发还是硬件设计？"
            用户："Web开发"
            AI："[RECOMMEND]很好！我来为你推荐Web开发项目..."
            """;
    }

    /**
     * 意图识别：判断是否应该推荐项目
     */
    private boolean analyzeIntent(String aiResponse, String userMessage) {
        // 方法1: 检查AI回复中的[RECOMMEND]标记（最优先）
        if (aiResponse.contains("[RECOMMEND]")) {
            log.info("AI决定推荐项目（标记触发）");
            return true;
        }

        // 方法2: 检查用户是否明确要求推荐（高优先级）
        String[] userKeywords = {
            "推荐", "有什么项目", "给我找", "我要", "开始", 
            "可以推荐", "帮我找", "有哪些", "来吧", "就这样",
            "看看", "找个", "想要", "需要", "搜索"
        };
        String lowerMessage = userMessage.toLowerCase();
        for (String keyword : userKeywords) {
            if (lowerMessage.contains(keyword)) {
                log.info("用户明确要求推荐项目：{}", keyword);
                return true;
            }
        }

        // 方法3: 检查用户是否提供了具体信息（中等优先级）
        // 如果用户消息包含具体领域、技能、需求词汇，倾向于推荐
        String[] contentKeywords = {
            "人工智能", "AI", "机器学习", "深度学习", "计算机视觉", "NLP",
            "Web", "前端", "后端", "全栈", "Java", "Python", "C++",
            "医学", "生物", "电子", "硬件", "软件", "算法",
            "竞赛", "科研", "实践", "实习"
        };
        int matchCount = 0;
        for (String keyword : contentKeywords) {
            if (lowerMessage.contains(keyword.toLowerCase())) {
                matchCount++;
            }
        }
        
        // 如果用户消息包含2个以上关键词，或消息长度>15字，倾向推荐
        if (matchCount >= 2 || userMessage.length() > 15) {
            log.info("用户提供了具体信息（匹配{}个关键词，长度{}），建议推荐", matchCount, userMessage.length());
            return true;
        }

        return false;
    }

    /**
     * 从历史对话中提取用户偏好
     */
    private String extractUserPreferences(List<AiChatMessage> historyMessages, String currentMessage) {
        StringBuilder preferences = new StringBuilder();
        preferences.append("用户兴趣和需求：\n");
        
        // 提取用户的所有发言
        for (AiChatMessage msg : historyMessages) {
            if ("user".equals(msg.getMessageType())) {
                preferences.append("- ").append(msg.getMessageContent()).append("\n");
            }
        }
        
        // 加上当前消息
        preferences.append("- ").append(currentMessage);
        
        return preferences.toString();
    }

    /**
     * 智能推荐项目
     */
    private List<ProjectRecommendationVo> smartRecommend(String userPreferences, List<HitProjectVo> availableProjects) {
        try {
            String projectsInfo = buildProjectsInfo(availableProjects);
            String promptText = buildSmartRecommendPrompt(userPreferences, projectsInfo);
            
            // 调用通义千问获取推荐
            String aiResponse = callQwenForRecommend(promptText);
            
            // 解析推荐结果
            List<ProjectRecommendation> recommendations = parseAiResponse(aiResponse);
            
            // 组装完整信息
            return buildRecommendationVos(recommendations, availableProjects);
            
        } catch (Exception e) {
            log.error("智能推荐失败", e);
            return new ArrayList<>();
        }
    }

    /**
     * 构建智能推荐的Prompt
     */
    private String buildSmartRecommendPrompt(String userPreferences, String projectsInfo) {
        return String.format("""
            根据用户在对话中表达的兴趣和需求，从项目列表中推荐所有符合条件的项目。
            
            %s
            
            可用项目列表:
            %s
            
            推荐要求：
            1. 综合考虑用户的专业背景、技能水平、兴趣方向、项目类型偏好
            2. 推荐所有匹配度60分以上的项目
            3. 按匹配度从高到低排序
            4. 给出简洁的推荐理由（30字以内）
            
            请严格按照以下JSON格式返回：
            {
              "recommendations": [
                {
                  "projectId": 项目ID(数字),
                  "reason": "推荐理由",
                  "matchScore": 匹配度(0-100)
                }
              ]
            }
            
            注意：只返回JSON，不要有其他文字。
            """,
            userPreferences, projectsInfo);
    }

    /**
     * 调用通义千问（多轮对话模式）
     */
    private String callQwenWithContext(List<Message> messages) {
        try {
            Generation gen = new Generation();
            
            GenerationParam param = GenerationParam.builder()
                .apiKey(dashScopeConfig.getApiKey())
                .model(dashScopeConfig.getModel().getName())
                .messages(messages)
                .temperature(0.8f)  // 提高温度，让对话更自然
                .topP(dashScopeConfig.getModel().getTopP())
                .maxTokens(dashScopeConfig.getModel().getMaxTokens())
                .enableSearch(false)  // 对话模式不需要搜索
                .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                .build();
            
            GenerationResult result = gen.call(param);
            String response = result.getOutput().getChoices().get(0).getMessage().getContent();
            
            log.info("通义千问对话响应: {}", response);
            return response;
            
        } catch (Exception e) {
            log.error("调用通义千问失败", e);
            throw new RuntimeException("AI服务调用失败: " + e.getMessage(), e);
        }
    }

    /**
     * 调用通义千问（推荐模式）
     */
    private String callQwenForRecommend(String promptText) {
        try {
            Generation gen = new Generation();
            
            List<Message> messages = Arrays.asList(
                Message.builder()
                    .role(Role.SYSTEM.getValue())
                    .content("你是一个专业的项目推荐助手，擅长分析用户需求并推荐合适的项目。")
                    .build(),
                Message.builder()
                    .role(Role.USER.getValue())
                    .content(promptText)
                    .build()
            );
            
            GenerationParam param = GenerationParam.builder()
                .apiKey(dashScopeConfig.getApiKey())
                .model(dashScopeConfig.getModel().getName())
                .messages(messages)
                .temperature(0.3f)  // 降低温度，让推荐更精确
                .topP(dashScopeConfig.getModel().getTopP())
                .maxTokens(dashScopeConfig.getModel().getMaxTokens())
                .enableSearch(false)
                .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                .build();
            
            GenerationResult result = gen.call(param);
            String response = result.getOutput().getChoices().get(0).getMessage().getContent();
            
            log.info("通义千问推荐响应: {}", response);
            return response;
            
        } catch (Exception e) {
            log.error("调用通义千问推荐失败", e);
            throw new RuntimeException("AI推荐服务调用失败: " + e.getMessage(), e);
        }
    }

    /**
     * 保存用户消息
     */
    private void saveUserMessage(Long sessionId, String messageContent) {
        AiChatMessage message = new AiChatMessage();
        message.setSessionId(sessionId);
        message.setMessageType("user");
        message.setMessageContent(messageContent);
        messageMapper.insert(message);
    }

    /**
     * 保存AI回复消息
     */
    private void saveAiMessage(Long sessionId, String aiMessage, List<ProjectRecommendationVo> recommendations) {
        AiChatMessage message = new AiChatMessage();
        message.setSessionId(sessionId);
        message.setMessageType("ai");
        message.setMessageContent(aiMessage);
        
        // 将推荐项目转为JSON
        if (CollUtil.isNotEmpty(recommendations)) {
            message.setRecommendationsJson(JSON.toJSONString(recommendations));
        }
        
        messageMapper.insert(message);
    }

    /**
     * 更新会话标题（根据首条消息）
     */
    private void updateSessionTitle(Long sessionId, String firstMessage) {
        AiChatSession session = sessionMapper.selectById(sessionId);
        if (session != null && "新对话".equals(session.getSessionTitle())) {
            // 截取前20个字符作为标题
            String title = firstMessage.length() > 20 
                ? firstMessage.substring(0, 20) + "..." 
                : firstMessage;
            session.setSessionTitle(title);
            sessionMapper.updateById(session);
        }
    }

    /**
     * 获取可用的项目列表
     */
    private List<HitProjectVo> getAvailableProjects(Boolean onlyPublic) {
        HitProjectBo queryBo = new HitProjectBo();

        if (Boolean.TRUE.equals(onlyPublic)) {
            queryBo.setVisibility("public");
        }

        // 只查询招募中或进行中的项目
        // queryBo.setStatus("recruiting"); // 可根据需要设置

        return projectService.queryList(queryBo);
    }

    /**
     * 构建项目信息字符串
     */
    private String buildProjectsInfo(List<HitProjectVo> projects) {
        StringBuilder sb = new StringBuilder();
        int index = 1;

        for (HitProjectVo project : projects) {
            sb.append(index++).append(". ");
            sb.append("项目ID: ").append(project.getProjectId()).append(", ");
            sb.append("项目名称: ").append(project.getProjectName()).append(", ");

            if (StrUtil.isNotBlank(project.getProjectDescription())) {
                sb.append("描述: ").append(project.getProjectDescription()).append(", ");
            }

            if (StrUtil.isNotBlank(project.getProjectCategory())) {
                sb.append("分类: ").append(project.getProjectCategory()).append(", ");
            }

            if (StrUtil.isNotBlank(project.getProjectType())) {
                sb.append("类型: ").append(project.getProjectType());
            }

            sb.append("\n");
        }

        return sb.toString();
    }

    /**
     * 构建AI提示词
     */
    private String buildPrompt(String userInterest, String projectsInfo) {
        return String.format("""
            你是一个专业的项目推荐助手。根据用户的兴趣描述，从以下项目列表中推荐所有符合条件的项目。

            用户兴趣: %s

            可用项目列表:
            %s

            请分析用户的兴趣，推荐所有与用户兴趣匹配的项目（匹配度60分以上）。对于每个推荐的项目：
            1. 给出项目ID
            2. 简要说明推荐理由（50字以内）
            3. 给出匹配度分数（0-100）

            推荐原则：
            - 优先推荐匹配度高的项目
            - 可以推荐多个项目，只要它们与用户兴趣相关
            - 匹配度60分以上的项目都应该推荐
            - 按照匹配度从高到低排序

            请严格按照以下JSON格式返回，不要包含任何其他文字：
            {
              "recommendations": [
                {
                  "projectId": 项目ID(数字),
                  "reason": "推荐理由",
                  "matchScore": 匹配度分数(0-100的整数)
                }
              ]
            }

            注意：
            - 只返回JSON数据，不要有任何额外的文字说明
            - projectId必须是上述列表中存在的项目ID
            - 如果没有合适的项目（匹配度都低于60分），返回空数组
            """,
            userInterest, projectsInfo);
    }

    /**
     * 调用通义千问模型
     */
    private String callQwenModel(String promptText) {
        try {
            // 创建Generation实例
            Generation gen = new Generation();

            // 构建消息列表
            List<Message> messages = Arrays.asList(
                Message.builder()
                    .role(Role.SYSTEM.getValue())
                    .content("你是一个专业的项目推荐助手，擅长分析用户需求并推荐合适的项目。")
                    .build(),
                Message.builder()
                    .role(Role.USER.getValue())
                    .content(promptText)
                    .build()
            );

            // 构建请求参数
            GenerationParam param = GenerationParam.builder()
                .apiKey(dashScopeConfig.getApiKey())
                .model(dashScopeConfig.getModel().getName())
                .messages(messages)
                .temperature(dashScopeConfig.getModel().getTemperature().floatValue())
                .topP(dashScopeConfig.getModel().getTopP())
                .maxTokens(dashScopeConfig.getModel().getMaxTokens())
                .enableSearch(dashScopeConfig.getModel().getEnableSearch())
                .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                .build();

            // 调用API
            GenerationResult result = gen.call(param);

            // 提取响应内容
            String responseContent = result.getOutput().getChoices().get(0).getMessage().getContent();

            log.info("通义千问原始响应: {}", responseContent);
            return responseContent;

        } catch (ApiException | NoApiKeyException | InputRequiredException e) {
            log.error("调用通义千问失败", e);
            throw new RuntimeException("AI服务调用失败: " + e.getMessage(), e);
        }
    }

    /**
     * 解析AI响应
     */
    private List<ProjectRecommendation> parseAiResponse(String aiResponse) {
        List<ProjectRecommendation> recommendations = new ArrayList<>();

        try {
            // 清理响应文本，提取JSON部分
            String jsonStr = extractJson(aiResponse);

            if (StrUtil.isBlank(jsonStr)) {
                log.warn("AI响应中未找到有效的JSON数据");
                return recommendations;
            }

            JSONObject jsonObject = JSON.parseObject(jsonStr);
            JSONArray recommendationsArray = jsonObject.getJSONArray("recommendations");

            if (recommendationsArray != null && !recommendationsArray.isEmpty()) {
                for (int i = 0; i < recommendationsArray.size(); i++) {
                    JSONObject item = recommendationsArray.getJSONObject(i);

                    ProjectRecommendation recommendation = new ProjectRecommendation();
                    recommendation.setProjectId(item.getLong("projectId"));
                    recommendation.setReason(item.getString("reason"));
                    recommendation.setMatchScore(item.getInteger("matchScore"));

                    recommendations.add(recommendation);
                }
            }

        } catch (Exception e) {
            log.error("解析AI响应失败: {}", aiResponse, e);
        }

        return recommendations;
    }

    /**
     * 从文本中提取JSON
     */
    private String extractJson(String text) {
        if (StrUtil.isBlank(text)) {
            return null;
        }

        // 移除markdown代码块标记
        text = text.replaceAll("```json\\s*", "");
        text = text.replaceAll("```\\s*", "");
        text = text.trim();

        // 查找JSON对象的起始和结束位置
        int startIndex = text.indexOf("{");
        int endIndex = text.lastIndexOf("}");

        if (startIndex >= 0 && endIndex > startIndex) {
            return text.substring(startIndex, endIndex + 1);
        }

        return text;
    }

    /**
     * 组装推荐结果VO
     */
    private List<ProjectRecommendationVo> buildRecommendationVos(
            List<ProjectRecommendation> recommendations,
            List<HitProjectVo> availableProjects) {

        List<ProjectRecommendationVo> result = new ArrayList<>();

        for (ProjectRecommendation rec : recommendations) {
            // 查找对应的项目信息
            HitProjectVo project = availableProjects.stream()
                .filter(p -> p.getProjectId().equals(rec.getProjectId()))
                .findFirst()
                .orElse(null);

            if (project != null) {
                ProjectRecommendationVo vo = new ProjectRecommendationVo();
                vo.setProject(project);
                vo.setReason(rec.getReason());
                vo.setMatchScore(rec.getMatchScore());
                result.add(vo);
            }
        }

        return result;
    }

    /**
     * 生成友好的AI回复消息
     */
    private String buildAiMessage(String userInterest, List<ProjectRecommendationVo> recommendations) {
        if (CollUtil.isEmpty(recommendations)) {
            return String.format("根据您对'%s'的兴趣，很抱歉暂时没有找到特别匹配的项目。建议您换个描述试试，或者浏览其他项目。",
                userInterest);
        }

        StringBuilder message = new StringBuilder();
        message.append(String.format("根据您对'%s'的兴趣，我为您推荐以下%d个项目：\n\n",
            userInterest, recommendations.size()));

        int index = 1;
        for (ProjectRecommendationVo vo : recommendations) {
            message.append(String.format("%d. **%s**（匹配度：%d%%）\n   %s\n\n",
                index++,
                vo.getProject().getProjectName(),
                vo.getMatchScore(),
                vo.getReason()));
        }

        message.append("点击项目可以查看详细信息。祝您找到心仪的项目！");

        return message.toString();
    }
}
