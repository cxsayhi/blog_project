package org.example.enumerate;

public enum Objectenum {
    BLOG(1),
    COMMENT(2),
    FOLLOWER(3),
    REPLY(4),
    TAG(5),
    USER(6);
    private Integer code;
    Objectenum(Integer code) {
        this.code = code;
    }
    public Integer getCode() {
        return code;
    }
}
