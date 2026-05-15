package com.hxx.gym.training.controller;

import com.hxx.gym.common.result.Result;
import com.hxx.gym.training.entity.ChatRoom;
import com.hxx.gym.training.entity.ChatRoomMember;
import com.hxx.gym.training.entity.Friend;
import com.hxx.gym.training.entity.TrainingChat;
import com.hxx.gym.training.service.ChatRoomService;
import com.hxx.gym.training.service.FriendService;
import com.hxx.gym.training.service.TrainingChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/chat")
public class TrainingChatController {

    @Autowired
    private TrainingChatService trainingChatService;

    @Autowired
    private ChatRoomService chatRoomService;

    @Autowired
    private FriendService friendService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String PRIVATE_CHAT_KEY_PREFIX = "chat:private:";

    @PostMapping("/send")
    public Result<java.util.Map<String, Object>> sendMessage(@RequestBody java.util.Map<String, Object> requestData) {
        try {
            Long userId = Long.valueOf(requestData.get("userId").toString());
            String message = (String) requestData.get("message");

            // 保存用户消息
            TrainingChat userChat = new TrainingChat();
            userChat.setUserId(userId);
            userChat.setMessage(message);
            userChat.setSenderType("USER");
            userChat.setSendTime(new Date());
            userChat.setStatus("SENT");
            trainingChatService.addChat(userChat);

            // 生成教练回复
            String coachResponse = trainingChatService.generateCoachResponse(message);

            // 保存教练回复
            TrainingChat coachChat = new TrainingChat();
            coachChat.setUserId(userId);
            coachChat.setMessage(coachResponse);
            coachChat.setSenderType("COACH");
            coachChat.setSendTime(new Date());
            coachChat.setStatus("SENT");
            trainingChatService.addChat(coachChat);

            // 构建响应
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("userMessage", userChat);
            response.put("coachMessage", coachChat);

            return Result.success(response);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("发送消息失败: " + e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    public Result<List<TrainingChat>> getChatsByUserId(@PathVariable Long userId) {
        try {
            List<TrainingChat> chats = trainingChatService.getChatsByUserId(userId);
            return Result.success(chats);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取聊天记录失败: " + e.getMessage());
        }
    }

    @PutMapping("/status/{id}")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            trainingChatService.updateStatus(id, status);
            return Result.success("更新状态成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("更新状态失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/user/{userId}")
    public Result<String> deleteChatsByUserId(@PathVariable Long userId) {
        try {
            trainingChatService.deleteByUserId(userId);
            return Result.success("删除聊天记录成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("删除聊天记录失败: " + e.getMessage());
        }
    }

    // WebSocket连接地址
    @GetMapping("/ws/info")
    public Result<java.util.Map<String, String>> getWebSocketInfo() {
        java.util.Map<String, String> info = new java.util.HashMap<>();
        info.put("wsUrl", "/ws/chat");
        return Result.success(info);
    }

    // 聊天房相关接口
    @PostMapping("/room")
    public Result<ChatRoom> createRoom(@RequestBody java.util.Map<String, Object> requestData) {
        try {
            ChatRoom chatRoom = new ChatRoom();
            chatRoom.setRoomName((String) requestData.get("roomName"));
            chatRoom.setRoomType((String) requestData.get("roomType"));
            chatRoom.setCreatorId(Integer.valueOf(requestData.get("creatorId").toString()));
            List<Integer> memberIds = (List<Integer>) requestData.get("memberIds");
            ChatRoom createdRoom = chatRoomService.createRoom(chatRoom, memberIds);
            return Result.success(createdRoom);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("创建聊天房失败: " + e.getMessage());
        }
    }

    @GetMapping("/room/{id}")
    public Result<ChatRoom> getRoomById(@PathVariable Integer id) {
        try {
            ChatRoom room = chatRoomService.getRoomById(id);
            return Result.success(room);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取聊天房失败: " + e.getMessage());
        }
    }

    @GetMapping("/room/user/{userId}")
    public Result<List<ChatRoom>> getRoomsByUserId(@PathVariable Integer userId) {
        try {
            List<ChatRoom> rooms = chatRoomService.getRoomsByUserId(userId);
            return Result.success(rooms);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取聊天房列表失败: " + e.getMessage());
        }
    }

    @PutMapping("/room")
    public Result<ChatRoom> updateRoom(@RequestBody ChatRoom chatRoom) {
        try {
            ChatRoom updatedRoom = chatRoomService.updateRoom(chatRoom);
            return Result.success(updatedRoom);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("更新聊天房失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/room/{id}")
    public Result<String> deleteRoom(@PathVariable Integer id) {
        try {
            chatRoomService.deleteRoom(id);
            return Result.success("删除聊天房成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("删除聊天房失败: " + e.getMessage());
        }
    }

    @PostMapping("/room/{roomId}/member")
    public Result<String> addMember(@PathVariable Integer roomId, @RequestBody java.util.Map<String, Object> requestData) {
        try {
            Integer userId = Integer.valueOf(requestData.get("userId").toString());
            String role = (String) requestData.get("role");
            chatRoomService.addMember(roomId, userId, role);
            return Result.success("添加成员成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("添加成员失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/room/{roomId}/member/{userId}")
    public Result<String> removeMember(@PathVariable Integer roomId, @PathVariable Integer userId) {
        try {
            chatRoomService.removeMember(roomId, userId);
            return Result.success("移除成员成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("移除成员失败: " + e.getMessage());
        }
    }

    @GetMapping("/room/{roomId}/members")
    public Result<List<ChatRoomMember>> getMembersByRoomId(@PathVariable Integer roomId) {
        try {
            List<ChatRoomMember> members = chatRoomService.getMembersByRoomId(roomId);
            return Result.success(members);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取成员列表失败: " + e.getMessage());
        }
    }

    // 好友相关接口
    @PostMapping("/friend/request")
    public Result<String> sendFriendRequest(@RequestBody java.util.Map<String, Object> requestData) {
        try {
            Integer userId = Integer.valueOf(requestData.get("userId").toString());
            Integer friendId = Integer.valueOf(requestData.get("friendId").toString());
            friendService.sendFriendRequest(userId, friendId);
            return Result.success("发送好友请求成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("发送好友请求失败: " + e.getMessage());
        }
    }

    @PostMapping("/friend/accept/{requestId}")
    public Result<String> acceptFriendRequest(@PathVariable Integer requestId) {
        try {
            friendService.acceptFriendRequest(requestId);
            return Result.success("接受好友请求成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("接受好友请求失败: " + e.getMessage());
        }
    }

    @PostMapping("/friend/reject/{requestId}")
    public Result<String> rejectFriendRequest(@PathVariable Integer requestId) {
        try {
            friendService.rejectFriendRequest(requestId);
            return Result.success("拒绝好友请求成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("拒绝好友请求失败: " + e.getMessage());
        }
    }

    @GetMapping("/friend/user/{userId}")
    public Result<List<Friend>> getFriendsByUserId(@PathVariable Integer userId) {
        try {
            List<Friend> friends = friendService.getFriendsByUserId(userId);
            return Result.success(friends);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取好友列表失败: " + e.getMessage());
        }
    }

    @GetMapping("/friend/requests/{userId}")
    public Result<List<Friend>> getFriendRequestsByUserId(@PathVariable Integer userId) {
        try {
            List<Friend> requests = friendService.getFriendRequestsByUserId(userId);
            return Result.success(requests);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取好友请求列表失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/friend/{userId}/{friendId}")
    public Result<String> deleteFriend(@PathVariable Integer userId, @PathVariable Integer friendId) {
        try {
            friendService.deleteFriend(userId, friendId);
            return Result.success("删除好友成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("删除好友失败: " + e.getMessage());
        }
    }

    @GetMapping("/friend/check/{userId}/{friendId}")
    public Result<java.util.Map<String, Boolean>> checkFriend(@PathVariable Integer userId, @PathVariable Integer friendId) {
        try {
            boolean isFriend = friendService.isFriend(userId, friendId);
            java.util.Map<String, Boolean> result = new java.util.HashMap<>();
            result.put("isFriend", isFriend);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("检查好友关系失败: " + e.getMessage());
        }
    }

    @GetMapping("/history")
    public Result<List<java.util.Map<String, Object>>> getHistory(@RequestParam Long trainerId, @RequestParam Long studentId, 
                                                               @RequestParam(required = false, defaultValue = "1") Integer page, 
                                                               @RequestParam(required = false, defaultValue = "50") Integer size) {
        try {
            // 生成聊天会话的唯一键，确保顺序一致
            String chatKey = PRIVATE_CHAT_KEY_PREFIX + Math.min(trainerId, studentId) + ":" + Math.max(trainerId, studentId);
            
            // 从Redis获取消息列表
            List<java.util.Map<String, Object>> messages = (List<java.util.Map<String, Object>>) redisTemplate.opsForValue().get(chatKey);
            
            if (messages == null) {
                messages = new java.util.ArrayList<>();
            }
            
            // 处理分页
            int start = (page - 1) * size;
            int end = start + size;
            if (start >= messages.size()) {
                messages = new java.util.ArrayList<>();
            } else if (end > messages.size()) {
                messages = messages.subList(start, messages.size());
            } else {
                messages = messages.subList(start, end);
            }
            
            return Result.success(messages);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取历史消息失败: " + e.getMessage());
        }
    }
}
