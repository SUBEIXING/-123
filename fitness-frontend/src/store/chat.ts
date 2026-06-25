import { reactive } from 'vue'

// 全局聊天状态 - 跨页面共享
let _stompClient: any = null

export const chatState = reactive({
  unread: 0,
  wsConnected: false,
  pendingMessages: [] as any[],
  currentUserId: 0,
  trainerId: 0,
  trainerName: '',
  studentId: 0,
  studentName: '',
})

export function getStomp() { return _stompClient }
export function setStomp(c: any) { _stompClient = c }

// 事件系统
export function notifyNewMessage(msg: any) {
  chatState.pendingMessages.push(msg)
  if (chatState.pendingMessages.length > 200) chatState.pendingMessages.shift()
  chatState.unread++
  window.dispatchEvent(new CustomEvent('new-message'))
}

export function clearUnread() {
  chatState.unread = 0
}

export function drainPending(): any[] {
  const msgs = [...chatState.pendingMessages]
  chatState.pendingMessages = []
  return msgs
}
