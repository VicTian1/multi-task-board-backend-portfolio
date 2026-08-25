package com.yutian.multi_task_board_backend.service;

import com.yutian.multi_task_board_backend.entity.Role;
import com.yutian.multi_task_board_backend.exception.RoleNotFoundException;

public interface RoleService {


    Role findByRoleName(String roleName) throws RoleNotFoundException;
}
