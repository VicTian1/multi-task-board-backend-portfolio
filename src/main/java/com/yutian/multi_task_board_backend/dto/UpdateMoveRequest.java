package com.yutian.multi_task_board_backend.dto;

import com.yutian.multi_task_board_backend.entity.TaskStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class UpdateMoveRequest {


    private TaskStatus status;

    @NotNull(message = "Index cannot be null")
    @Min(value = 0, message = "Index must be non-negative")
    private Integer index;

    public UpdateMoveRequest(){

    }

    public UpdateMoveRequest(TaskStatus status, Integer index) {
        this.status = status;
        this.index = index;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public Integer getIndex() {
        return index;
    }

    public void setIndex(Integer index) {
        this.index = index;
    }
}
