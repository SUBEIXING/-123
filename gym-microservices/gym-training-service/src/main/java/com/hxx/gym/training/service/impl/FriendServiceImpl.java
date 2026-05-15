package com.hxx.gym.training.service.impl;

import com.hxx.gym.training.entity.Friend;
import com.hxx.gym.training.mapper.FriendMapper;
import com.hxx.gym.training.service.FriendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class FriendServiceImpl implements FriendService {

    @Autowired
    private FriendMapper friendMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String FRIENDS_KEY_PREFIX = "friend:list:user:";
    private static final String FRIEND_REQUESTS_KEY_PREFIX = "friend:requests:user:";
    private static final long CACHE_EXPIRE_TIME = 3600; // 1小时

    @Override
    public void sendFriendRequest(Integer userId, Integer friendId) {
        // 检查是否已经是好友或已经发送过请求
        Friend existingFriend = friendMapper.getFriendByUserIds(userId, friendId);
        if (existingFriend == null) {
            Friend friend = new Friend();
            friend.setUserId(userId);
            friend.setFriendId(friendId);
            friend.setStatus("PENDING");
            friend.setSendTime(new Date());
            friendMapper.insert(friend);
            
            // 清除缓存
            redisTemplate.delete(FRIEND_REQUESTS_KEY_PREFIX + friendId);
        }
    }

    @Override
    public void acceptFriendRequest(Integer requestId) {
        // 先获取好友请求信息，以便清除相关缓存
        Friend friendRequest = friendMapper.selectById(requestId);
        
        Friend friend = new Friend();
        friend.setId(requestId);
        friend.setStatus("ACCEPTED");
        friend.setAcceptTime(new Date());
        friendMapper.updateById(friend);
        
        // 清除缓存
        if (friendRequest != null) {
            redisTemplate.delete(FRIEND_REQUESTS_KEY_PREFIX + friendRequest.getFriendId());
            redisTemplate.delete(FRIENDS_KEY_PREFIX + friendRequest.getUserId());
            redisTemplate.delete(FRIENDS_KEY_PREFIX + friendRequest.getFriendId());
        }
    }

    @Override
    public void rejectFriendRequest(Integer requestId) {
        // 先获取好友请求信息，以便清除相关缓存
        Friend friendRequest = friendMapper.selectById(requestId);
        
        Friend friend = new Friend();
        friend.setId(requestId);
        friend.setStatus("REJECTED");
        friendMapper.updateById(friend);
        
        // 清除缓存
        if (friendRequest != null) {
            redisTemplate.delete(FRIEND_REQUESTS_KEY_PREFIX + friendRequest.getFriendId());
        }
    }

    @Override
    public List<Friend> getFriendsByUserId(Integer userId) {
        String key = FRIENDS_KEY_PREFIX + userId;
        // 先从缓存获取
        List<Friend> friends = (List<Friend>) redisTemplate.opsForValue().get(key);
        if (friends == null) {
            // 缓存未命中，从数据库获取
            friends = friendMapper.getFriendsByUserId(userId);
            if (friends != null) {
                // 存入缓存
                redisTemplate.opsForValue().set(key, friends, CACHE_EXPIRE_TIME, TimeUnit.SECONDS);
            }
        }
        return friends;
    }

    @Override
    public List<Friend> getFriendRequestsByUserId(Integer userId) {
        String key = FRIEND_REQUESTS_KEY_PREFIX + userId;
        // 先从缓存获取
        List<Friend> requests = (List<Friend>) redisTemplate.opsForValue().get(key);
        if (requests == null) {
            // 缓存未命中，从数据库获取
            requests = friendMapper.getFriendRequestsByUserId(userId);
            if (requests != null) {
                // 存入缓存
                redisTemplate.opsForValue().set(key, requests, CACHE_EXPIRE_TIME, TimeUnit.SECONDS);
            }
        }
        return requests;
    }

    @Override
    public void deleteFriend(Integer userId, Integer friendId) {
        friendMapper.deleteFriend(userId, friendId);
        
        // 清除缓存
        redisTemplate.delete(FRIENDS_KEY_PREFIX + userId);
        redisTemplate.delete(FRIENDS_KEY_PREFIX + friendId);
    }

    @Override
    public boolean isFriend(Integer userId, Integer friendId) {
        Friend friend = friendMapper.getFriendByUserIds(userId, friendId);
        return friend != null && "ACCEPTED".equals(friend.getStatus());
    }
}
