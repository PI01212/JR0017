package com.system.AOP;

import com.system.entity.ResponseResult;
import com.system.entity.User;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.UserService; // 1. 导入 UserService
import com.system.utils.AuthUtils;     // 1. 导入 AuthUtils
import com.system.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
@Aspect
@Component
public class AuthAspect {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired // 2. 注入 UserService 用于查询用户实体
    private UserService userService;

    @Around("@annotation(com.system.annotation.RequireAuth)")
    public Object checkAuth(ProceedingJoinPoint joinPoint) throws Throwable {
        try {
            // 获取当前请求
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

            if (attributes == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "请求上下文为空");
            }

            HttpServletRequest request = attributes.getRequest();

            // 1. 从请求头获取 token
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseResult.errorResult(
                        AppHttpCodeEnum.NO_OPERATOR_AUTH, "未提供有效的认证令牌");
            }

            String token = authHeader.replace("Bearer ", "");

            // 2. 解析和验证 token
            if (!jwtUtil.validateToken(token)) {
                return ResponseResult.errorResult(
                        AppHttpCodeEnum.NO_OPERATOR_AUTH, "无效或过期的认证令牌");
            }

            // ✅ 【修正步骤 1】直接从 JwtUtil 解析出用户 ID，而不是从 ThreadLocal 拿
            // 因为此时 ThreadLocal 还是空的
            String userIdStr = jwtUtil.getUserIdFromToken(token);

            if (userIdStr == null || userIdStr.trim().isEmpty()) {
                log.error("Token 中无法提取用户 ID");
                return ResponseResult.errorResult(
                        AppHttpCodeEnum.NO_OPERATOR_AUTH, "无法解析用户信息");
            }

            Long userId;
            try {
                userId = Long.parseLong(userIdStr);
            } catch (NumberFormatException e) {
                log.error("用户 ID 格式错误: {}", userIdStr);
                return ResponseResult.errorResult(
                        AppHttpCodeEnum.NO_OPERATOR_AUTH, "用户 ID 格式错误");
            }

            // ✅ 【修正步骤 2】使用解析出的 ID 查询数据库
            User user = userService.getById(userId);

            if (user == null) {
                log.warn("用户不存在，ID: {}", userId);
                return ResponseResult.errorResult(
                        AppHttpCodeEnum.NO_OPERATOR_AUTH, "用户不存在");
            }

            // ✅ 【修正步骤 3】现在才将 User 对象存入 ThreadLocal，供后续业务使用
            AuthUtils.setCurrentUser(user);

            // 获取角色 (可选，用于日志)
            String userRole = jwtUtil.getRoleFromToken(token);
            log.info("用户认证通过：userId={}, username={}, role={}", userId, user.getUsername(), userRole);

            // 继续执行原方法
            return joinPoint.proceed();

        } catch (NumberFormatException e) {
            log.error("用户 ID 格式错误", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH, "用户 ID 格式错误");
        } catch (Exception e) {
            log.error("权限校验失败", e);
            return ResponseResult.errorResult(
                    AppHttpCodeEnum.NO_OPERATOR_AUTH, "权限校验失败：" + e.getMessage());
        } finally {
            // ⚠️ 重要：清理 ThreadLocal，防止内存泄漏或线程复用导致的数据污染
            // 如果你的项目有全局拦截器 (Interceptor) 在 afterCompletion 中清理，这里可以注释掉
            // 如果没有，必须在这里清理！
            AuthUtils.clear();
        }
    }
}