package org.clean.cms.tag.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.clean.cms.tag.dto.TagModifyDTO;
import org.clean.cms.tag.dto.TagSaveDTO;
import org.clean.cms.tag.query.TagPageQuery;
import org.clean.cms.tag.service.TagService;
import org.clean.cms.tag.vo.TagVO;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("cms/tag")
@RequiredArgsConstructor
@Tag(name = "文章标签管理")
public class TagController {

    private final TagService tagService;

    @GetMapping("page")
    @Operation(summary = "标签-分页查询")
    @OperateType.Log(title = "标签-分页查询")
    public R<Page<TagVO>> page(Page<TagVO> page, TagPageQuery query) {
        Page<TagVO> result = tagService.pageTag(page, query);
        return R.ok(result);
    }

    @GetMapping("list")
    @Operation(summary = "标签-列表查询")
    public R<Iterable<TagVO>> list(TagPageQuery query) {
        Iterable<TagVO> result = tagService.listTag(query);
        return R.ok(result);
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "获取标签详情")
    public R<TagVO> detail(@PathVariable Long id) {
        TagVO tagVO = tagService.getTagById(id);
        return R.ok(tagVO);
    }

    @PostMapping("save")
    @SaCheckPermission("cms:tag:add")
    @Operation(summary = "添加标签")
    @OperateType.Log(title = "添加标签", operateType = OperateType.INSERT, module = "cms", targetType = "tag")
    public R<?> save(@Valid @RequestBody TagSaveDTO saveDTO) {
        tagService.saveTag(saveDTO);
        return R.ok("添加成功");
    }

    @PostMapping("update")
    @SaCheckPermission("cms:tag:update")
    @Operation(summary = "更新标签")
    @OperateType.Log(title = "更新标签", operateType = OperateType.UPDATE, module = "cms", targetType = "tag")
    public R<?> update(@Valid @RequestBody TagModifyDTO modifyDTO) {
        tagService.updateTag(modifyDTO);
        return R.ok("更新成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("cms:tag:delete")
    @Operation(summary = "删除标签")
    @OperateType.Log(title = "删除标签", operateType = OperateType.DELETE, module = "cms", targetType = "tag")
    public R<?> delete(@PathVariable Long id) {
        tagService.deleteTag(id);
        return R.ok("删除成功");
    }

    @PostMapping("state/update")
    @SaCheckPermission("cms:tag:update")
    @Operation(summary = "启用/禁用标签")
    @OperateType.Log(title = "启用/禁用标签", operateType = OperateType.UPDATE, module = "cms", targetType = "tag")
    public R<?> changeState(
            @Parameter(description = "标签ID") @RequestParam Long id,
            @Parameter(description = "状态: 0-禁用, 1-启用") @RequestParam Integer state) {
        tagService.updateState(id, state);
        return R.ok(state == 1 ? "标签已启用" : "标签已禁用");
    }

    @GetMapping("code/check")
    @Operation(summary = "检查标签编码是否存在")
    public R<Boolean> checkCode(
            @Parameter(description = "标签编码") @RequestParam String code,
            @Parameter(description = "排除的标签ID") @RequestParam(required = false) Long excludeId) {
        boolean exists = tagService.checkCodeExists(code, excludeId);
        return R.ok(exists);
    }
}