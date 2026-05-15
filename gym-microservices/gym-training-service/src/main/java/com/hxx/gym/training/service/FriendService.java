package com.hxx.gym.training.service;

import com.hxx.gym.training.entity.Friend;
import java.util.List;

public interface FriendService {
    void sendFriendRequest(Integer userId, Integer friendId);
    void acceptFriendRequest(Integer requestId);
    void rejectFriendRequest(Integer requestId);
    List<Friend> getFriendsByUserId(Integer userId);
    List<Friend> getFriendRequestsByUserId(Integer userId);
    void deleteFriend(Integer userId, Integer friendId);
    boolean isFriend(Integer userId, Integer friendId);
}
