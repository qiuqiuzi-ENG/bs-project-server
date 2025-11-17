package org.dromara.hit.ai.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.dromara.hit.ai.domain.dto.ChatMessageDto;
import org.dromara.hit.ai.domain.vo.AiChatSessionVo;
import org.dromara.hit.ai.domain.vo.ChatHistoryVo;
import org.dromara.hit.ai.domain.vo.ChatResponseVo;
import org.dromara.hit.ai.service.IAiChatService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AI聊天控制器
 *
 * @author HIT
 * @date 2025-01-27
 */
@Validated
@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/ai/chat")
public class AiChatController extends BaseController {

    private final IAiChatService aiChatService;

    /**
     * AI项目推荐聊天接口（支持会话持久化）
     * 用户发送兴趣描述，AI返回推荐项目列表
     */
    @Log(title = "AI项目推荐", businessType = BusinessType.OTHER)
    @PostMapping("/recommend")
    public R<ChatResponseVo> recommend(@Valid @RequestBody ChatMessageDto chatMessageDto) {
        try {
            ChatResponseVo response = aiChatService.chat(chatMessageDto);

            if (Boolean.TRUE.equals(response.getSuccess())) {
                return R.ok(response);
            } else {
                return R.fail(response.getErrorMessage(), response);
            }

        } catch (Exception e) {
            log.error("AI推荐处理异常", e);
            return R.fail("AI服务暂时不可用，请稍后重试");
        }
    }

    /**
     * 简单的项目推荐接口（GET方式，用于快速测试）
     *
     * @param interest 用户兴趣描述
     * @param onlyPublic 是否只推荐公开项目，默认false
     * @return AI推荐响应
     */
    @GetMapping("/quick-recommend")
    public R<ChatResponseVo> quickRecommend(
            @RequestParam String interest,
            @RequestParam(defaultValue = "false") Boolean onlyPublic) {

        try {
            ChatResponseVo response = aiChatService.recommendProjects(interest, onlyPublic);

            if (Boolean.TRUE.equals(response.getSuccess())) {
                return R.ok(response);
            } else {
                return R.fail(response.getErrorMessage(), response);
            }

        } catch (Exception e) {
            log.error("AI快速推荐处理异常", e);
            return R.fail("AI服务暂时不可用，请稍后重试");
        }
    }

    /**
     * 创建新会话
     *
     * @return 会话信息
     */
    @Log(title = "创建AI聊天会话", businessType = BusinessType.INSERT)
    @PostMapping("/session/create")
    public R<AiChatSessionVo> createSession() {
        try {
            Long userId = LoginHelper.getUserId();
            AiChatSessionVo session = aiChatService.createSession(userId);
            return R.ok(session);
        } catch (Exception e) {
            log.error("创建会话失败", e);
            return R.fail("创建会话失败");
        }
    }

    /**
     * 获取当前用户的会话列表
     *
     * @return 会话列表
     */
    @GetMapping("/session/list")
    public R<List<AiChatSessionVo>> getSessionList() {
        try {
            Long userId = LoginHelper.getUserId();
            List<AiChatSessionVo> sessions = aiChatService.getSessionList(userId);
            return R.ok(sessions);
        } catch (Exception e) {
            log.error("获取会话列表失败", e);
            return R.fail("获取会话列表失败");
        }
    }

    /**
     * 获取会话详情（包含所有消息）
     *
     * @param sessionId 会话ID
     * @return 会话详情
     */
    @GetMapping("/session/{sessionId}")
    public R<ChatHistoryVo> getSessionDetail(@PathVariable Long sessionId) {
        try {
            ChatHistoryVo history = aiChatService.getSessionDetail(sessionId);
            return R.ok(history);
        } catch (Exception e) {
            log.error("获取会话详情失败", e);
            return R.fail("获取会话详情失败");
        }
    }

    /**
     * 删除会话
     *
     * @param sessionId 会话ID
     * @return 是否成功
     */
    @Log(title = "删除AI聊天会话", businessType = BusinessType.DELETE)
    @DeleteMapping("/session/{sessionId}")
    public R<Void> deleteSession(@PathVariable Long sessionId) {
        try {
            Boolean success = aiChatService.deleteSession(sessionId);
            return success ? R.ok() : R.fail("删除失败");
        } catch (Exception e) {
            log.error("删除会话失败", e);
            return R.fail("删除会话失败");
        }
    }

    /**
     * 健康检查接口
     */
    @GetMapping("/health")
    public R<String> health() {
        return R.ok("AI服务运行正常");
    }
}

