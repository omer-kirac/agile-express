import { Client } from '@stomp/stompjs';

class WebSocketService {
  constructor() {
    this.stompClient = null;
    this.subscriptions = new Map();
    this.reconnectAttempts = 0;
    this.maxReconnectAttempts = 5;
    this.reconnectTimeout = 3000; // 3 saniye
  }

  connect() {
    const token = localStorage.getItem('token');
    if (!token) {
      console.error('WebSocket bağlantısı için token bulunamadı');
      return;
    }

    try {
     
      this.stompClient = new Client({
        brokerURL: `ws://localhost:8086/ws?token=${token}`,
        connectHeaders: {
          'Authorization': `Bearer ${token}`
        },
        debug: function (str) {
          console.log('STOMP Debug:', str);
        },
        reconnectDelay: 5000,
        heartbeatIncoming: 4000,
        heartbeatOutgoing: 4000
      });

     
      this.stompClient.onConnect = (frame) => {
        console.log('STOMP bağlantısı başarılı:', frame);
        this.reconnectAttempts = 0;

       
        this.subscriptions.forEach((callback, topic) => {
          console.log('Yeniden abone olunuyor:', topic);
          this.subscribe(topic, callback);
        });
      };

      
      this.stompClient.onDisconnect = () => {
        console.log('STOMP bağlantısı koptu');
        this.handleReconnect();
      };

      
      this.stompClient.onStompError = (frame) => {
        console.error('STOMP hatası:', frame);
      };

      
      this.stompClient.activate();

    } catch (error) {
      console.error('STOMP bağlantısı oluşturulurken hata:', error);
      this.handleReconnect();
    }
  }

  handleReconnect() {
    if (this.reconnectAttempts < this.maxReconnectAttempts) {
      this.reconnectAttempts++;
      console.log(`STOMP yeniden bağlanma denemesi ${this.reconnectAttempts}/${this.maxReconnectAttempts}`);
      setTimeout(() => this.connect(), this.reconnectTimeout);
    } else {
      console.error('Maximum yeniden bağlanma denemesi aşıldı');
    }
  }

  subscribe(topic, callback) {
    if (!this.stompClient || !this.stompClient.connected) {
      console.error('STOMP bağlantısı açık değil');
      return;
    }

    try {
      console.log(`${topic} topic'ine abone olunuyor...`);
      
     
      const subscription = this.stompClient.subscribe(topic, (message) => {
        try {
          console.log('STOMP mesajı alındı:', message);
          const taskEvent = JSON.parse(message.body);
          console.log('İşlenmiş taskEvent:', taskEvent);
          callback(taskEvent);
        } catch (error) {
          console.error('STOMP mesajı işlenirken hata:', error);
        }
      });

    
      this.subscriptions.set(topic, callback);
      console.log(`${topic} topic'ine abone olundu`);
      console.log('Aktif subscription\'lar:', Array.from(this.subscriptions.keys()));

      return subscription;
    } catch (error) {
      console.error('STOMP subscribe işlemi sırasında hata:', error);
    }
  }

  unsubscribe(topic) {
    if (!this.stompClient || !this.stompClient.connected) {
      console.error('STOMP bağlantısı açık değil');
      return;
    }

    try {
      
      const subscription = this.stompClient.subscriptions[topic];
      if (subscription) {
        subscription.unsubscribe();
        this.subscriptions.delete(topic);
        console.log(`${topic} topic'inden abone olma kaldırıldı`);
      }
    } catch (error) {
      console.error('STOMP unsubscribe işlemi sırasında hata:', error);
    }
  }

  disconnect() {
    if (this.stompClient) {
      this.stompClient.deactivate();
      this.subscriptions.clear();
      console.log('STOMP bağlantısı kapatıldı');
    }
  }
}


const websocketService = new WebSocketService();
export default websocketService;