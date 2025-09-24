package org.example.DTO;

import lombok.Data;

import java.util.Date;
@Data
public class FollowReturn {
    Long id;
    Long followerId;
    long followeeId;
    Date createdAt;
}
