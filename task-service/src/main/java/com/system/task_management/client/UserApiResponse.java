package com.system.task_management.client;

public class UserApiResponse {
    private String message;
    private UserInfo data;

    public UserApiResponse() {
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public UserInfo getData() {
        return data;
    }

    public void setData(UserInfo data) {
        this.data = data;
    }
}
