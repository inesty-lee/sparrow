package org.clean.common.secure;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 租户上下文单元测试：设置/取值/默认值/嵌套恢复/清理
 */
class TenantContextHolderTest {

    @AfterEach
    void tearDown() {
        TenantContextHolder.clear();
    }

    @Test
    @DisplayName("未设置时取默认租户")
    void defaultTenantWhenUnset() {
        assertNull(TenantContextHolder.getTenantId());
        assertEquals(TenantContextHolder.DEFAULT_TENANT_ID, TenantContextHolder.getTenantIdOrDefault());
    }

    @Test
    @DisplayName("设置后可读取")
    void setAndGet() {
        TenantContextHolder.setTenantId(5L);
        assertEquals(5L, TenantContextHolder.getTenantId());
        TenantContextHolder.setTenantCode("T5");
        assertEquals("T5", TenantContextHolder.getTenantCode());
    }

    @Test
    @DisplayName("executeWithTenant 执行后恢复原租户")
    void executeWithTenantRestores() {
        TenantContextHolder.setTenantId(1L);
        TenantContextHolder.executeWithTenant(9L, () -> assertEquals(9L, TenantContextHolder.getTenantId()));
        assertEquals(1L, TenantContextHolder.getTenantId());
    }

    @Test
    @DisplayName("executeWithTenant 支持嵌套")
    void executeWithTenantNested() {
        TenantContextHolder.setTenantId(1L);
        TenantContextHolder.executeWithTenant(2L, () ->
                TenantContextHolder.executeWithTenant(3L, () ->
                        assertEquals(3L, TenantContextHolder.getTenantId())));
        assertEquals(1L, TenantContextHolder.getTenantId());
    }

    @Test
    @DisplayName("executeWithoutTenantFilter 执行后恢复忽略标记")
    void executeWithoutTenantFilterRestores() {
        TenantContextHolder.setIgnoreTenant(false);
        TenantContextHolder.executeWithoutTenantFilter(() -> {
            assertEquals(true, TenantContextHolder.isIgnoreTenant());
        });
        assertEquals(false, TenantContextHolder.isIgnoreTenant());
    }

    @Test
    @DisplayName("executeWithTenant 异常时也恢复原租户")
    void executeWithTenantRestoresOnException() {
        TenantContextHolder.setTenantId(1L);
        AtomicReference<RuntimeException> caught = new AtomicReference<>();
        try {
            TenantContextHolder.executeWithTenant(7L, () -> {
                throw new IllegalStateException("boom");
            });
        } catch (IllegalStateException e) {
            caught.set(e);
        }
        assertEquals("boom", caught.get().getMessage());
        assertEquals(1L, TenantContextHolder.getTenantId());
    }

    @Test
    @DisplayName("clear 清空全部上下文")
    void clearWipesAll() {
        TenantContextHolder.setTenantId(5L);
        TenantContextHolder.setTenantCode("T5");
        TenantContextHolder.setIgnoreTenant(true);
        TenantContextHolder.clear();
        assertNull(TenantContextHolder.getTenantId());
        assertNull(TenantContextHolder.getTenantCode());
        assertEquals(false, TenantContextHolder.isIgnoreTenant());
    }
}
