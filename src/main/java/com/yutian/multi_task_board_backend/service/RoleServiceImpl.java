package com.yutian.multi_task_board_backend.service;

import com.yutian.multi_task_board_backend.dao.RoleRepository;
import com.yutian.multi_task_board_backend.entity.Role;

import com.yutian.multi_task_board_backend.exception.RoleNotFoundException;
import org.springframework.stereotype.Service;


@Service
public class RoleServiceImpl implements RoleService{

    private final RoleRepository roleRepository;
    public RoleServiceImpl(RoleRepository roleRepository){
        this.roleRepository=roleRepository;
    }


    @Override
    public Role findByRoleName(String roleName) {
        return roleRepository.findByName(roleName)
                .orElseThrow(()->new RoleNotFoundException(""));
    }
}
