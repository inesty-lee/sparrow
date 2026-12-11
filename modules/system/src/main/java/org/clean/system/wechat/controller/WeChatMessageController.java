package org.clean.system.wechat.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.alibaba.fastjson2.JSONObject;
import com.mybatisflex.core.paginate.Page;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.wechat.dto.WeChatCustomerMessageDTO;
import org.clean.system.wechat.dto.WeChatTemplateMessageDTO;
import org.clean.system.wechat.entity.SysWechatMessageLog;
import org.clean.system.wechat.service.WeChatFanService;
import org.clean.system.wechat.service.WeChatMessageService;
import org.clean.system.wechat.vo.WeChatFanOptionVO;
import org.clean.system.wechat.vo.WeChatTemplateVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.clean.common.log.OperateType;

@RestController
@RequestMapping("/wechat/message")
@RequiredArgsConstructor
public class WeChatMessageController {

    private final WeChatMessageService messageService;
    private final WeChatFanService fanService;

    @GetMapping("template/list")
    @SaCheckPermission("system:wechat:message:send")
    public R<List<WeChatTemplateVO>> templateList(@RequestParam Long accountId) {
        return R.ok(messageService.listTemplates(accountId));
    }

    @PostMapping("template/add")
    @SaCheckPermission("system:wechat:message:send")
    @OperateType.Log(title = "添加模板", operateType = OperateType.INSERT, module = "system", targetType = "wechatMessage")
    public R<String> addTemplate(@RequestParam Long accountId, @RequestParam String templateIdShort) {
        return R.ok(messageService.addTemplate(accountId, templateIdShort));
    }

    @DeleteMapping("template/delete")
    @SaCheckPermission("system:wechat:message:send")
    @OperateType.Log(title = "删除模板", operateType = OperateType.DELETE, module = "system", targetType = "wechatMessage")
    public R<?> deleteTemplate(@RequestParam Long accountId, @RequestParam String templateId) {
        messageService.deleteTemplate(accountId, templateId);
        return R.ok();
    }

    @GetMapping("fan/page")
    @SaCheckPermission("system:wechat:message:send")
    public R<Page<WeChatFanOptionVO>> fanPage(@RequestParam(defaultValue = "1") Integer pageNumber,
                                              @RequestParam(defaultValue = "10") Integer pageSize,
                                              @RequestParam Long accountId, String keyword) {
        return R.ok(fanService.pageOptions(pageNumber, pageSize, accountId, keyword));
    }

    @PostMapping("template")
    @SaCheckPermission("system:wechat:message:send")
    @OperateType.Log(title = "发送模板消息", operateType = OperateType.INSERT, module = "system", targetType = "wechatMessage")
    public R<JSONObject> sendTemplate(@RequestBody WeChatTemplateMessageDTO dto) {
        return R.ok(messageService.sendTemplate(dto));
    }

    @PostMapping("customer")
    @SaCheckPermission("system:wechat:message:send")
    @OperateType.Log(title = "发送客服消息", operateType = OperateType.INSERT, module = "system", targetType = "wechatMessage")
    public R<JSONObject> sendCustomer(@RequestBody WeChatCustomerMessageDTO dto) {
        return R.ok(messageService.sendCustomer(dto));
    }

    @GetMapping("logs")
    @SaCheckPermission("system:wechat:message:list")
    public R<Page<SysWechatMessageLog>> logs(@RequestParam(defaultValue = "1") Integer pageNumber,
                                             @RequestParam(defaultValue = "10") Integer pageSize,
                                             Long accountId, String openId, String msgType) {
        return R.ok(messageService.pageLogs(pageNumber, pageSize, accountId, openId, msgType));
    }
}
