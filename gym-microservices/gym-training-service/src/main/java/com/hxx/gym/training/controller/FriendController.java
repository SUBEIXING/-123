package com.hxx.gym.training.controller;

import com.hxx.gym.training.service.FriendService;
import com.hxx.gym.common.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/friend-requests")
public class FriendController {

    @Autowired
    private FriendService friendService;

    // 接受好友请求
    @PostMapping("/{id}/accept")
    public Result acceptFriendRequest(@PathVariable Integer id) {
        friendService.acceptFriendRequest(id);
        return Result.success("好友请求已接受");
    }

    // 拒绝好友请求
    @PostMapping("/{id}/reject")
    public Result rejectFriendRequest(@PathVariable Integer id) {
        friendService.rejectFriendRequest(id);
        return Result.success("好友请求已拒绝");
    }

    // 获取用户的好友列表
    @GetMapping("/user/{userId}")
    public Result getFriendsByUserId(@PathVariable Integer userId) {
        return Result.success(friendService.getFriendsByUserId(userId));
    }

    // 获取用户的好友请求列表
    @GetMapping("/requests/user/{userId}")
    public Result getFriendRequestsByUserId(@PathVariable Integer userId) {
        return Result.success(friendService.getFriendRequestsByUserId(userId));
    }

    // 发送好友请求
    @PostMapping("/send")
    public Result sendFriendRequest(@RequestParam Integer userId, @RequestParam Integer friendId) {
        friendService.sendFriendRequest(userId, friendId);
        return Result.success("好友请求已发送");
    }

    // 删除好友
    @DeleteMapping("/delete")
    public Result deleteFriend(@RequestParam Integer userId, @RequestParam Integer friendId) {
        friendService.deleteFriend(userId, friendId);
        return Result.success("好友已删除");
    }
}
