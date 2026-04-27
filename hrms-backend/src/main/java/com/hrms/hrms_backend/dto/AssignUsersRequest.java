package com.hrms.hrms_backend.dto;

import java.util.List;

public class AssignUsersRequest {

    private List<Long> userIds;

    public List<Long> getUserIds() {
        return userIds;
    }

    public void setUserIds(List<Long> userIds) {
        this.userIds = userIds;
    }
}