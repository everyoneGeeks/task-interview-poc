package com.poc.taskpoc.config;

import org.kie.api.task.UserGroupCallback;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Configuration
@Primary
@Component
public class UserTaskGroup implements UserGroupCallback {

    private static final List<String> ALL_GROUPS = List.of(
            "HR",
            "Back office",
            "Sales",
            "Manager",
            "Admin",
            "HR_Managers",
            "Back office_Managers",
            "Sales_Managers",
            "Manager_Managers",
            "Admin_Managers");

    @Override
    public boolean existsUser(String userId) {
        return true;
    }

    @Override
    public boolean existsGroup(String groupId) {
        return true;
    }

    @Override
    public List<String> getGroupsForUser(String userId) {
        return new ArrayList<>(ALL_GROUPS);
    }
}