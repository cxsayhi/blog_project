package org.example.enumerate;

public enum Notificationenum {
    NEW_LIKE(1),
    NEW_FOLLOWER(2),
    NEW_COMMENT(3),
    NEW_REPLY(4);
    private Integer code;
    Notificationenum(Integer code) {
        this.code = code;
    }
    public Integer getCode() {
        return code;
    }
}
