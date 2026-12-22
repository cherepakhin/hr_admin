package ru.perm.v.hradmin.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import ru.perm.v.hradmin.controller.StringToDirectionConverter;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final HandlerInterceptor noCacheInterceptor;
    private final StringToDirectionConverter directionConverter;

    public WebConfig(NoCacheInterceptor noCacheInterceptor, StringToDirectionConverter directionConverter) {
        this.noCacheInterceptor = noCacheInterceptor;
        this.directionConverter = directionConverter;
    }

    @Override
    public void addInterceptors(org.springframework.web.servlet.config.annotation.InterceptorRegistry registry) {
        registry.addInterceptor(noCacheInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/css/**", "/js/**", "/images/**", "/webjars/**");
    }

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(directionConverter);
    }
}
