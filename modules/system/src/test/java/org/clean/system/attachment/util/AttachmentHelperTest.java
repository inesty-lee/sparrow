package org.clean.system.attachment.util;

import org.clean.system.attachment.mapper.SysAttachmentMapper;
import org.clean.system.attachment.vo.AttachmentVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 附件业务工具的纯字符串部分测试（不依赖数据库）
 */
class AttachmentHelperTest {

    /** mapper 传 null：只要不走查询分支就不会 NPE */
    private final AttachmentHelper helper = new AttachmentHelper(null);

    @Test
    @DisplayName("逗号分隔 ID 串解析：正常/空白/非法段")
    void parseIds() {
        assertEquals(List.of(1L, 2L, 3L), helper.parseIds("1,2,3"));
        assertEquals(List.of(1L, 3L), helper.parseIds("1, abc, 3"));  // 非数字段跳过
        assertEquals(List.of(1L, 2L), helper.parseIds(" 1 , 2 ,"));
        assertTrue(helper.parseIds(null).isEmpty());
        assertTrue(helper.parseIds("").isEmpty());
        assertTrue(helper.parseIds("，，").isEmpty());
    }

    @Test
    @DisplayName("ID 列表拼接为逗号分隔串")
    void joinIds() {
        assertEquals("1,2,3", helper.joinIds(java.util.List.of(1L, 2L, 3L)));
        assertEquals("", helper.joinIds(java.util.List.of()));
        assertEquals("", helper.joinIds(null));
    }

    @Test
    @DisplayName("解析-拼接往返一致")
    void parseJoinRoundTrip() {
        String idsStr = "11,22,33";
        assertEquals(idsStr, helper.joinIds(helper.parseIds(idsStr)));
    }

    @Test
    @DisplayName("listByIds：ID 串为空时返回空列表（不查库）")
    void listByIdsWithEmptyInput() {
        // helper 构造时 mapper 传 null，只要不走查询分支就不会 NPE
        assertTrue(helper.listByIds(null).isEmpty());
        assertTrue(helper.listByIds("").isEmpty());
    }
}
