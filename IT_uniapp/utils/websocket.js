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
    this.currentToken = null
    this.currentUserType = null
  }

  connect(token, userType = null) {
    if (this.ws) {
      return
    }

    this.currentToken = token
    this.currentUserType = userType

    let wsUrl = `ws://localhost:8080/ws/chat?token=${token}`
    if (userType) {
      wsUrl += `&userType=${userType}`
    }
    
    try {
      this.ws = uni.connectSocket({
        url: wsUrl,
        success: () => {
        },
        fail: (err) => {
          this.handleReconnect(token, userType)
        }
      })

      this.ws.onOpen(() => {
        this.reconnectAttempts = 0
        this.connectHandlers.forEach(handler => handler())
      })
      
      this.ws.onMessage((event) => {
        try {
          const message = JSON.parse(event.data)
          this.messageHandlers.forEach(handler => handler(message))
        } catch (error) {
        }
      })
      
      this.ws.onError((error) => {
        this.errorHandlers.forEach(handler => handler(error))
      })
      
      this.ws.onClose((event) => {
        this.disconnectHandlers.forEach(handler => handler())
        this.handleReconnect(token, userType)
      })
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
    if (!this.ws) {
      return
    }
    
    try {
      const messageStr = JSON.stringify(message)
      this.ws.send({
        data: messageStr,
        success: () => {
        },
        fail: (err) => {
        }
      })
    } catch (error) {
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
    return this.ws !== null
  }
}

export default new WebSocketService()
