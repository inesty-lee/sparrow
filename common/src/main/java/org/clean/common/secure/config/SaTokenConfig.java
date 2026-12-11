package org.clean.common.secure.config;

import cn.dev33.satoken.exception.SaTokenException;
import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.constants.ApiConstants;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.AuthRealmManager;
import org.clean.common.secure.SessionUser;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token权限配置
 * <p>
 * 登录校验在本拦截器中统一处理；接口级权限由 Controller 方法上的
 * {@code @SaCheckPermission} 注解校验（SaInterceptor 默认开启注解鉴权）。
 */
@Configuration
@Slf4j
public class SaTokenConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        log.info("=========================初始化登录拦截===================================");

        // 注册Sa-Token拦截器，校验规则为StpUtil.checkLogin()登录校验
        registry.addInterceptor(new SaInterceptor(handle -> {
            // 指定一条match规则
            SaRouter
                    // 拦截所有路由
                    .match("/**")
                    // 排除登录接口
                    .notMatch(ApiConstants.ADMIN_API_PREFIX + ApiConstants.Common.AUTH + "/login")
                    .notMatch(ApiConstants.MOBILE_API_PREFIX + ApiConstants.Common.AUTH + "/login")
                    .notMatch(ApiConstants.PORTAL_API_PREFIX + ApiConstants.Common.AUTH + "/login")
                    .notMatch(ApiConstants.MOBILE_API_PREFIX + ApiConstants.Common.AUTH + "/register")
                    .notMatch(ApiConstants.MOBILE_API_PREFIX + ApiConstants.Common.AUTH + "/forgot-password")
                    // 排除静态资源
                    .notMatch("/static/**", "/favicon.ico", "/error")
                    // 排除监控端点（Docker 健康检查）
                    .notMatch("/actuator/**")
                    // 排除Swagger相关
                    .notMatch("/doc.html", "/webjars/**", "/swagger-resources/**", "/v3/api-docs/**")
                    // 排除CMS公开接口（移动端/门户端访问）
                    .notMatch("/cms/article/page")
                    .notMatch("/cms/article/detail/**")
                    .notMatch("/cms/category/list")
                    .notMatch("/cms/tag/list")
                    .notMatch("/api/cms/**")
                    // 公开 API 命名空间
                    .notMatch("/api/open/**")
                    // 微信公众号回调、JS-SDK、网页授权为公开接口
                    .notMatch("/wechat/callback/**")
                    .notMatch("/wechat/jsSdk/**")
                    .notMatch("/wechat/oauth/**")
                    // 执行认证函数（按请求所属认证域校验）
                    .check(r -> AuthRealmManager.currentLogic().checkLogin());

            // 角色权限认证 - 管理端需要管理员角色
            // 注意：角色校验需要查询数据库，建议使用 Sa-Token 的权限注解替代
            SaRouter.match(ApiConstants.ADMIN_API_PREFIX + "/**")
                    .notMatch(ApiConstants.ADMIN_API_PREFIX + ApiConstants.Common.AUTH + "/**")
                    .check(r -> {
                        // 获取当前用户
                        SessionUser user = AuthContextHolder.getUser();
                        if (user == null) {
                            throw new SaTokenException("用户未登录");
                        }
                        // 注意：SessionUser 不包含角色信息，建议使用 @SaCheckRole 注解或 StpUtil.checkRole() 方法
                        // 这里暂时只做登录校验，具体角色权限由 StpInterfaceImpl 处理
                    });

        })).addPathPatterns("/**");
    }
}