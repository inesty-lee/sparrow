package org.clean.system.datapermission;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 注册菜单级数据权限拦截器
 */
@Configuration
@RequiredArgsConstructor
public class MenuDataScopeWebConfig implements WebMvcConfigurer {

    private final MenuDataScopeInterceptor menuDataScopeInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(menuDataScopeInterceptor).addPathPatterns("/**");
    }
}
