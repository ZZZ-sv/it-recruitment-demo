class WebSocketService {
  constructor() {
    this.ws = null
    this.reconnectAttempts = 0
    this.maxReconnectAttempts = 5
    this.reconnectDelay = 3000
    this.messageHandlers = []
    this.connectHandlers = []
    this.disconnectHandlers = []
    this.errorHandlers = []
  }

  connect(token, userType = null) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      return
    }

    const wsProtocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
    let wsUrl = `${wsProtocol}//${window.location.host}/ws/chat?token=${token}`
    if (userType) {
      wsUrl += `&userType=${userType}`
    }
    
    try {
      this.ws = new WebSocket(wsUrl)
      
      this.ws.onopen = () => {
        this.reconnectAttempts = 0
        this.connectHandlers.forEach(handler => handler())
      }
      
      this.ws.onmessage = (event) => {
        try {
          const message = JSON.parse(event.data)
          this.messageHandlers.forEach(handler => handler(message))
        } catch (error) {
        }
      }
      
      this.ws.onerror = (error) => {
        this.errorHandlers.forEach(handler => handler(error))
      }
      
      this.ws.onclose = (event) => {
        this.disconnectHandlers.forEach(handler => handler())
        this.handleReconnect(token, userType)
      }
    } catch (error) {
      this.handleReconnect(token, userType)
    }
  }

  handleReconnect(token, userType = null) {
    if (this.reconnectAttempts < this.maxReconnectAttempts) {
      this.reconnectAttempts++
      setTimeout(() => {
        this.connect(token, userType)
      }, this.reconnectDelay)
    }
  }

  disconnect() {
    if (this.ws) {
      this.ws.close()
      this.ws = null
      this.reconnectAttempts = 0
    }
  }

  sendMessage(message) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      const messageStr = JSON.stringify(message)
      this.ws.send(messageStr)
    }
  }

  sendChatMessage(receiverId, receiverType, content, jobId = null) {
    const message = {
      type: 'message',
      receiverId,
      receiverType,
      content,
      jobId
    }
    this.sendMessage(message)
  }

  markAsRead(senderId, senderType, jobId = null) {
    const message = {
      type: 'mark_read',
      senderId,
      senderType,
      jobId
    }
    this.sendMessage(message)
  }

  getHistory(otherUserId, otherUserType, jobId) {
    const message = {
      type: 'get_history',
      otherUserId,
      otherUserType,
      jobId
    }
    this.sendMessage(message)
  }

  onMessage(handler) {
    this.messageHandlers.push(handler)
    return () => {
      const index = this.messageHandlers.indexOf(handler)
      if (index > -1) {
        this.messageHandlers.splice(index, 1)
      }
    }
  }

  onConnect(handler) {
    this.connectHandlers.push(handler)
    return () => {
      const index = this.connectHandlers.indexOf(handler)
      if (index > -1) {
        this.connectHandlers.splice(index, 1)
      }
    }
  }

  onDisconnect(handler) {
    this.disconnectHandlers.push(handler)
    return () => {
      const index = this.disconnectHandlers.indexOf(handler)
      if (index > -1) {
        this.disconnectHandlers.splice(index, 1)
      }
    }
  }

  onError(handler) {
    this.errorHandlers.push(handler)
    return () => {
      const index = this.errorHandlers.indexOf(handler)
      if (index > -1) {
        this.errorHandlers.splice(index, 1)
      }
    }
  }

  isConnected() {
    return this.ws && this.ws.readyState === WebSocket.OPEN
  }
}

export default new WebSocketService()
