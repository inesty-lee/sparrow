package org.clean.system.todo.controller;

import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.todo.service.TodoCenterService;
import org.clean.system.todo.vo.DoneVO;
import org.clean.system.todo.vo.TodoVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("todo")
@Tag(name = "待办中心")
public class TodoCenterController {

    private final TodoCenterService todoCenterService;

    @GetMapping("list")
    @Operation(summary = "获取待办列表（前10条）")
    public R<List<TodoVO>> list() {
        return R.ok(todoCenterService.getMyTodoList());
    }

    @GetMapping("count")
    @Operation(summary = "获取待办数量")
    public R<Long> count() {
        return R.ok(todoCenterService.getMyTodoCount());
    }

    @GetMapping("page")
    @Operation(summary = "分页查询待办")
    public R<Page<TodoVO>> page(
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String todoType) {
        Page<TodoVO> page = new Page<>(pageNumber, pageSize);
        return R.ok(todoCenterService.getMyTodoPage(page, todoType));
    }

    @GetMapping("done/page")
    @Operation(summary = "分页查询已办")
    public R<Page<DoneVO>> donePage(
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String todoType) {
        Page<DoneVO> page = new Page<>(pageNumber, pageSize);
        return R.ok(todoCenterService.getMyDonePage(page, todoType));
    }
}
