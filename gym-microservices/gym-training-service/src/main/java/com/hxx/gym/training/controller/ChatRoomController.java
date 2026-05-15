package com.hxx.gym.training.controller;

import com.hxx.gym.training.entity.ChatRoom;
import com.hxx.gym.training.service.ChatRoomService;
import com.hxx.gym.common.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/chat-rooms")
public class ChatRoomController {

    @Autowired
    private ChatRoomService chatRoomService;

    // 创建聊天房
    @PostMapping
    public Result createRoom(@RequestBody ChatRoom chatRoom, @RequestParam(required = false) List<Integer> memberIds) {
        return Result.success(chatRoomService.createRoom(chatRoom, memberIds));
    }

    // 获取用户的聊天房列表
    @GetMapping("/user/{userId}")
    public Result getRoomsByUserId(@PathVariable Integer userId) {
        return Result.success(chatRoomService.getRoomsByUserId(userId));
    }

    // 获取聊天房详情
    @GetMapping("/{id}")
    public Result getRoomById(@PathVariable Integer id) {
        return Result.success(chatRoomService.getRoomById(id));
    }

    // 更新聊天房
    @PutMapping
    public Result updateRoom(@RequestBody ChatRoom chatRoom) {
        return Result.success(chatRoomService.updateRoom(chatRoom));
    }

    // 删除聊天房
    @DeleteMapping("/{id}")
    public Result deleteRoom(@PathVariable Integer id) {
        chatRoomService.deleteRoom(id);
        return Result.success("聊天房已删除");
    }

    // 添加成员
    @PostMapping("/{roomId}/members")
    public Result addMember(@PathVariable Integer roomId, @RequestParam Integer userId, @RequestParam String role) {
        chatRoomService.addMember(roomId, userId, role);
        return Result.success("成员已添加");
    }

    // 移除成员
    @DeleteMapping("/{roomId}/members/{userId}")
    public Result removeMember(@PathVariable Integer roomId, @PathVariable Integer userId) {
        chatRoomService.removeMember(roomId, userId);
        return Result.success("成员已移除");
    }

    // 获取聊天房成员列表
    @GetMapping("/{roomId}/members")
    public Result getMembersByRoomId(@PathVariable Integer roomId) {
        return Result.success(chatRoomService.getMembersByRoomId(roomId));
    }
}
