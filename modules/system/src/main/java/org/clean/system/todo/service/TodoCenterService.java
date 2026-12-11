package org.clean.system.todo.service;


import com.mybatisflex.core.paginate.Page;
import org.clean.system.todo.vo.DoneVO;
import org.clean.system.todo.vo.TodoVO;

import java.util.List;

public interface TodoCenterService {

    List<TodoVO> getMyTodoList();

    long getMyTodoCount();

    Page<TodoVO> getMyTodoPage(Page<TodoVO> page, String todoType);

    Page<DoneVO> getMyDonePage(Page<DoneVO> page, String todoType);
}
