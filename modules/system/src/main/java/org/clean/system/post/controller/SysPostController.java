package org.clean.system.post.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.post.dto.PostModifyDTO;
import org.clean.system.post.dto.PostSaveDTO;
import org.clean.system.post.entity.SysPost;
import org.clean.system.post.query.PostPageQuery;
import org.clean.system.post.service.SysPostService;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;
import org.clean.common.log.OperateType;

@RestController
@RequestMapping("post")
@RequiredArgsConstructor
@Tag(name = "岗位管理")
public class SysPostController {

    private final SysPostService postService;

    @GetMapping("page")
    @Operation(summary = "岗位-分页")
    public R<Page<SysPost>> page(Page<SysPost> postPage, PostPageQuery postPageQuery) {
        Page<SysPost> page = postService.pagePost(postPage, postPageQuery);
        return R.ok(page);
    }

    @GetMapping("list")
    @Operation(summary = "岗位-列表")
    public R<List<SysPost>> list(PostPageQuery postPageQuery) {
        List<SysPost> list = postService.listPost(postPageQuery);
        return R.ok(list);
    }

    @PostMapping("save")
    @Operation(summary = "添加岗位")
    @SaCheckPermission("system:post:add")
    @OperateType.Log(title = "添加岗位", operateType = OperateType.INSERT, module = "system", targetType = "post")
    public R<?> savePost(@RequestBody PostSaveDTO postSaveDTO) {
        postService.savePost(postSaveDTO);
        return R.ok();
    }

    @PostMapping("update")
    @Operation(summary = "更新岗位")
    @SaCheckPermission("system:post:update")
    @OperateType.Log(title = "更新岗位", operateType = OperateType.UPDATE, module = "system", targetType = "post")
    public R<?> update(@RequestBody PostModifyDTO postModifyDTO) {
        postService.updatePost(postModifyDTO);
        return R.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除岗位")
    @SaCheckPermission("system:post:delete")
    @OperateType.Log(title = "删除岗位", operateType = OperateType.DELETE, module = "system", targetType = "post")
    public R<?> delete(@RequestParam Serializable serializableId) {
        postService.deletePost(serializableId);
        return R.ok();
    }

}
