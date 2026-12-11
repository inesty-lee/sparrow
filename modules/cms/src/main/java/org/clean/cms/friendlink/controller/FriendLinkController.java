package org.clean.cms.friendlink.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.cms.friendlink.entity.FriendLink;
import org.clean.cms.friendlink.service.FriendLinkService;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("cms/friendlink")
@RequiredArgsConstructor
@Tag(name = "友情链接管理")
public class FriendLinkController {

    private final FriendLinkService friendLinkService;

    @GetMapping("page")
    @Operation(summary = "友链-分页查询")
    public R<Page<FriendLink>> page(Page<FriendLink> page,
                                     @RequestParam(required = false) String name,
                                     @RequestParam(required = false) Integer status) {
        return R.ok(friendLinkService.pageFriendLink(page, name, status));
    }

    @PostMapping("save")
    @SaCheckPermission("cms:friendlink:add")
    @Operation(summary = "友链-新增修改")
    @OperateType.Log(title = "友链-新增修改", operateType = OperateType.UPDATE, module = "cms", targetType = "friendLink")
    public R<?> save(@RequestBody FriendLink friendLink) {
        friendLinkService.saveFriendLink(friendLink);
        return R.ok("保存成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("cms:friendlink:delete")
    @Operation(summary = "友链-删除")
    @OperateType.Log(title = "友链-删除", operateType = OperateType.DELETE, module = "cms", targetType = "friendLink")
    public R<?> delete(@PathVariable Long id) {
        friendLinkService.deleteFriendLink(id);
        return R.ok("删除成功");
    }
}
