package org.clean.common.desensitize;

import cn.dev33.satoken.stp.StpUtil;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import org.clean.common.annotation.Desensitize;
import org.clean.common.enums.DesensitizeType;
import org.clean.common.utils.DesensitizeUtil;

import java.io.IOException;

/**
 * 脱敏序列化器：配合 {@link Desensitize} 注解使用。
 *
 * <p>可见性判定：当前登录用户拥有注解指定的权限（或超管通配符 *）时输出明文，
 * 否则输出掩码；无登录上下文（异步线程、缓存序列化等）时按脱敏输出。
 */
public class DesensitizeSerializer extends JsonSerializer<String> implements ContextualSerializer {

    private DesensitizeType type;
    private String unmaskPermission = "system:data:unmask";

    public DesensitizeSerializer() {
        // 供 Jackson 实例化
    }

    private DesensitizeSerializer(DesensitizeType type, String unmaskPermission) {
        this.type = type;
        if (unmaskPermission != null && !unmaskPermission.isBlank()) {
            this.unmaskPermission = unmaskPermission;
        }
    }

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value == null) {
            gen.writeNull();
            return;
        }
        gen.writeString(shouldUnmask() ? value : DesensitizeUtil.mask(value, type));
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider prov, BeanProperty property) {
        Desensitize annotation = property == null ? null : property.getAnnotation(Desensitize.class);
        if (annotation == null) {
            return this;
        }
        return new DesensitizeSerializer(annotation.type(), annotation.unmaskPermission());
    }

    private boolean shouldUnmask() {
        try {
            return StpUtil.hasPermission(unmaskPermission);
        } catch (Exception e) {
            // 非 Web 请求上下文（无 token）：按脱敏输出，宁可少显示不可泄漏
            return false;
        }
    }
}
