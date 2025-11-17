package org.dromara.hit.ai.service;

import org.dromara.hit.ai.domain.dto.ChatMessageDto;
import org.dromara.hit.ai.domain.vo.AiChatSessionVo;
import org.dromara.hit.ai.domain.vo.ChatHistoryVo;
import org.dromara.hit.ai.domain.vo.ChatResponseVo;

import java.util.List;

/**
 * AI聊天服务接口
 *
 * @author HIT
 * @date 2025-01-27
 */
public interface IAiChatService {

    /**
     * 发送聊天消息并获取项目推荐
     *
     * @param chatMessageDto 聊天消息DTO
     * @return 聊天响应VO，包含AI回复和推荐项目列表
     */
    ChatResponseVo chat(ChatMessageDto chatMessageDto);

    /**
     * 根据用户兴趣推荐项目
     *
     * @param userInterest 用户兴趣描述
     * @param onlyPublic 是否只推荐公开项目
     * @return 聊天响应VO
     */
    ChatResponseVo recommendProjects(String userInterest, Boolean onlyPublic);

    /**
     * 创建新会话
     *
     * @param userId 用户ID
     * @return 会话信息
     */
    AiChatSessionVo createSession(Long userId);

    /**
     * 获取用户的会话列表
     *
     * @param userId 用户ID
     * @return 会话列表
     */
    List<AiChatSessionVo> getSessionList(Long userId);

    /**
     * 获取会话详情（包含所有消息）
     *
     * @param sessionId 会话ID
     * @return 会话详情
     */
    ChatHistoryVo getSessionDetail(Long sessionId);

    /**
     * 删除会话
     *
     * @param sessionId 会话ID
     * @return 是否成功
     */
    Boolean deleteSession(Long sessionId);
}

