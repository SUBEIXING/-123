// WebSocket测试脚本
const SockJS = require('sockjs-client');
const Stomp = require('stompjs');

// 测试学员端连接
function testStudentConnection() {
    console.log('=== 测试学员端连接 ===');
    const socket = new SockJS('http://localhost:8301/ws');
    const stompClient = Stomp.over(socket);
    
    stompClient.connect({ 'userId': '25' }, () => {
        console.log('学员端STOMP连接成功');
        
        // 订阅消息
        stompClient.subscribe('/user/queue/messages', (message) => {
            console.log('学员端收到消息:', message.body);
        });
        
        // 发送消息
        const message = {
            senderId: 25,
            receiverId: 20,
            content: '学员测试消息 ' + new Date().toLocaleString(),
            type: 'TEXT',
            timestamp: new Date().toISOString()
        };
        
        console.log('学员端发送消息:', message);
        stompClient.send('/app/sendPrivateMessage', {}, JSON.stringify(message));
        
        // 5秒后关闭连接
        setTimeout(() => {
            stompClient.disconnect();
            console.log('学员端连接已关闭');
        }, 5000);
    }, (error) => {
        console.error('学员端STOMP连接错误:', error);
    });
}

// 测试教练端连接
function testTrainerConnection() {
    console.log('\n=== 测试教练端连接 ===');
    const socket = new SockJS('http://localhost:8301/ws');
    const stompClient = Stomp.over(socket);
    
    stompClient.connect({ 'userId': '20' }, () => {
        console.log('教练端STOMP连接成功');
        
        // 订阅消息
        stompClient.subscribe('/user/queue/messages', (message) => {
            console.log('教练端收到消息:', message.body);
        });
        
        // 发送消息
        const message = {
            senderId: 20,
            receiverId: 25,
            content: '教练测试消息 ' + new Date().toLocaleString(),
            type: 'TEXT',
            timestamp: new Date().toISOString()
        };
        
        console.log('教练端发送消息:', message);
        stompClient.send('/app/sendPrivateMessage', {}, JSON.stringify(message));
        
        // 5秒后关闭连接
        setTimeout(() => {
            stompClient.disconnect();
            console.log('教练端连接已关闭');
        }, 5000);
    }, (error) => {
        console.error('教练端STOMP连接错误:', error);
    });
}

// 运行测试
testStudentConnection();
// 延迟1秒后测试教练端
setTimeout(testTrainerConnection, 1000);
