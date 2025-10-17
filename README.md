# Agile Express - Proje Yönetim Sistemi

Agile Express, mikroservis mimarisi kullanılarak geliştirilmiş modern bir proje yönetim sistemidir. Scrum ve Agile metodolojilerini destekleyen bu platform, ekiplerin projelerini, sprint'lerini ve görevlerini etkin bir şekilde yönetmesine olanak tanır.

## 📋 İçindekiler

- [Özellikler](#özellikler)
- [Mimari](#mimari)
- [Teknolojiler](#teknolojiler)
- [Kurulum](#kurulum)
- [Servisler](#servisler)
- [Konfigürasyon](#konfigürasyon)
- [Kullanım](#kullanım)
- [API Dokümantasyonu](#api-dokümantasyonu)
- [Güvenlik](#güvenlik)
- [Katkıda Bulunma](#katkıda-bulunma)

## ✨ Özellikler

- 🔐 **Güvenli Kimlik Doğrulama**: JWT tabanlı authentication ve Google OAuth2 desteği
- 📊 **Proje Yönetimi**: Kapsamlı proje oluşturma ve yönetim özellikleri
- 🏃 **Sprint Yönetimi**: Agile sprint planlama ve takip sistemi
- ✅ **Görev Yönetimi**: Detaylı görev oluşturma, atama ve takip
- 🔍 **Gelişmiş Arama**: Elasticsearch ile güçlü arama özellikleri
- 🔔 **Bildirim Sistemi**: Email ve gerçek zamanlı bildirimler
- 💬 **WebSocket Desteği**: Anlık güncellemeler ve gerçek zamanlı iletişim
- 🔄 **Event-Driven Architecture**: Kafka ile asenkron mesajlaşma
- 📱 **Modern UI**: React ve Vite ile geliştirilmiş responsive kullanıcı arayüzü

## 🏗️ Mimari

Proje mikroservis mimarisi prensiplerine göre tasarlanmıştır:

```
┌─────────────────┐
│  Frontend       │
│  (React)        │
└────────┬────────┘
         │
    ┌────┴────┐
    │ API     │
    │ Gateway │
    └────┬────┘
         │
    ┌────┴────────────────────────────────────┐
    │                                         │
┌───┴────┐  ┌──────┐  ┌──────┐  ┌──────┐    │
│ Auth   │  │Project│  │Sprint│  │ Task │    │
│Service │  │Service│  │Service│  │Service│   │
└───┬────┘  └───┬──┘  └───┬──┘  └───┬──┘    │
    │           │          │          │       │
    └───────────┴──────────┴──────────┴───────┘
                    │
         ┌──────────┼──────────┐
         │          │          │
    ┌────┴───┐ ┌───┴────┐ ┌───┴────┐
    │ Kafka  │ │ Redis  │ │Postgres│
    └────────┘ └────────┘ └────────┘
```

## 🛠️ Teknolojiler

### Backend
- **Java 17** - Ana programlama dili
- **Spring Boot 3.x** - Mikroservis framework'ü
- **Spring Security** - Güvenlik ve kimlik doğrulama
- **Spring Data JPA** - Veritabanı erişim katmanı
- **Apache Kafka** - Event streaming ve mesajlaşma
- **PostgreSQL** - İlişkisel veritabanı
- **Redis** - Cache ve session yönetimi
- **Elasticsearch** - Arama motoru
- **LDAP** - Kurumsal kimlik doğrulama
- **WebSocket** - Gerçek zamanlı iletişim

### Frontend
- **React 18** - UI framework'ü
- **Vite** - Build tool
- **React Router** - Routing
- **Axios** - HTTP client
- **Modern CSS** - Styling

### DevOps & Tools
- **Maven** - Dependency management
- **Docker** - Containerization
- **Git** - Version control

## 📦 Kurulum

### Gereksinimler

- Java 17 veya üzeri
- Node.js 18 veya üzeri
- PostgreSQL 14+
- Redis 6+
- Apache Kafka 3+
- Elasticsearch 8+
- Maven 3.8+
- LDAP Server (opsiyonel)

### 1. Repository'yi Klonlayın

```bash
git clone https://github.com/YOUR_USERNAME/agile-express.git
cd agile-express
```

### 2. Veritabanlarını Oluşturun

PostgreSQL'de aşağıdaki veritabanlarını oluşturun:

```sql
CREATE DATABASE project;
CREATE DATABASE sprint;
CREATE DATABASE task;
CREATE DATABASE users;
CREATE DATABASE notification;
```

### 3. Konfigürasyon Dosyalarını Hazırlayın

Her servis için `application.properties.example` dosyasını `application.properties` olarak kopyalayın ve gerekli değerleri doldurun:

```bash
# Örnek: Auth Server için
cd auth-server/src/main/resources
cp application.properties.example application.properties
# application.properties dosyasını düzenleyin
```

**Önemli:** `application.properties` dosyaları `.gitignore` tarafından hariç tutulmuştur. Hassas bilgilerinizi bu dosyalara ekleyin.

### 4. Gerekli Servisleri Başlatın

#### Redis
```bash
redis-server
```

#### Kafka & Zookeeper
```bash
# Zookeeper
bin/zookeeper-server-start.sh config/zookeeper.properties

# Kafka
bin/kafka-server-start.sh config/server.properties
```

#### Elasticsearch
```bash
# Docker ile
docker run -d -p 9200:9200 -e "discovery.type=single-node" elasticsearch:8.x
```

### 5. Backend Servislerini Başlatın

Her servis için:

```bash
cd [service-name]
mvn clean install
mvn spring-boot:run
```

Servisler şu portlarda çalışacaktır:
- Auth Server: 8081
- Sprint Service: 8082
- Task Service: 8083
- Project Service: 8084
- User Service: 8085
- WebSocket Server: 8086
- Search Service: 8087
- Notification Service: 8088

### 6. Frontend'i Başlatın

```bash
cd frontend-react
npm install
npm run dev
```

Frontend varsayılan olarak `http://localhost:5173` adresinde çalışacaktır.

## 🔧 Servisler

### Auth Server (Port: 8081)
Kimlik doğrulama ve yetkilendirme servisi. JWT token yönetimi, Google OAuth2 ve LDAP entegrasyonu sağlar.

**Özellikler:**
- JWT token oluşturma ve doğrulama
- Google OAuth2 login
- LDAP authentication
- Refresh token yönetimi

### Project Service (Port: 8084)
Proje yönetim servisi. Proje oluşturma, güncelleme ve silme işlemlerini yönetir.

**Özellikler:**
- Proje CRUD operasyonları
- Proje üyesi yönetimi
- Proje istatistikleri
- Kafka event publishing

### Sprint Service (Port: 8082)
Sprint planlama ve yönetim servisi.

**Özellikler:**
- Sprint oluşturma ve yönetimi
- Sprint durumu takibi
- Sprint raporlama
- Backlog yönetimi

### Task Service (Port: 8083)
Görev yönetim servisi.

**Özellikler:**
- Görev CRUD operasyonları
- Görev atama ve durum yönetimi
- Görev önceliklendirme
- Alt görev desteği

### User Service (Port: 8085)
Kullanıcı profil yönetim servisi.

**Özellikler:**
- Kullanıcı profil yönetimi
- Kullanıcı tercihleri
- Kullanıcı rolleri

### WebSocket Server (Port: 8086)
Gerçek zamanlı bildirim ve güncelleme servisi.

**Özellikler:**
- WebSocket bağlantı yönetimi
- Gerçek zamanlı event broadcasting
- Kafka consumer integration

### Search Service (Port: 8087)
Elasticsearch tabanlı arama servisi.

**Özellikler:**
- Full-text search
- Filtreleme ve sıralama
- Elasticsearch indexing
- Kafka event consumer

### Notification Service (Port: 8088)
Bildirim yönetim servisi.

**Özellikler:**
- Email bildirimleri
- Bildirim şablonları
- Bildirim geçmişi
- Kafka event consumer

## ⚙️ Konfigürasyon

### JWT Secret Key Oluşturma

Güvenli bir JWT secret key oluşturmak için:

```bash
# Linux/Mac
openssl rand -hex 32

# veya Python ile
python -c "import secrets; print(secrets.token_hex(32))"
```

### Google OAuth2 Kurulumu

1. [Google Cloud Console](https://console.cloud.google.com/) üzerinden yeni bir proje oluşturun
2. OAuth 2.0 Client ID oluşturun
3. Authorized redirect URIs'e `http://localhost:8081/login/oauth2/code/google` ekleyin
4. Client ID ve Client Secret'i `auth-server/application.properties` dosyasına ekleyin

### Gmail SMTP Kurulumu (Notification Service)

1. Gmail hesabınızda 2-Factor Authentication'ı aktif edin
2. App Password oluşturun
3. App Password'u `notification-service/application.properties` dosyasına ekleyin

### LDAP Kurulumu (Opsiyonel)

Kurumsal LDAP sunucunuz varsa:

```properties
spring.ldap.urls=ldap://your-ldap-server:389
spring.ldap.base=dc=yourcompany,dc=com
spring.ldap.username=cn=admin,dc=yourcompany,dc=com
spring.ldap.password=your-ldap-password
```

## 🚀 Kullanım

### API Endpoint Örnekleri

#### Authentication

```bash
# Login
POST http://localhost:8081/api/auth/login
Content-Type: application/json

{
  "username": "user@example.com",
  "password": "password123"
}

# Google OAuth2 Login
GET http://localhost:8081/oauth2/authorization/google
```

#### Project Management

```bash
# Proje Oluşturma
POST http://localhost:8084/api/projects
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "Yeni Proje",
  "description": "Proje açıklaması",
  "startDate": "2024-01-01",
  "endDate": "2024-12-31"
}

# Projeleri Listeleme
GET http://localhost:8084/api/projects
Authorization: Bearer {token}
```

#### Task Management

```bash
# Görev Oluşturma
POST http://localhost:8083/api/tasks
Authorization: Bearer {token}
Content-Type: application/json

{
  "title": "Yeni Görev",
  "description": "Görev detayları",
  "priority": "HIGH",
  "status": "TODO",
  "projectId": 1,
  "sprintId": 1
}
```

### WebSocket Bağlantısı

```javascript
const socket = new WebSocket('ws://localhost:8086/ws');

socket.onmessage = (event) => {
  const data = JSON.parse(event.data);
  console.log('Yeni bildirim:', data);
};
```

## 📚 API Dokümantasyonu

Detaylı API dokümantasyonu için Postman collection dosyalarını kullanabilirsiniz:
- `sprint-service/Sprint_Service_Test_Collection.postman_collection.json`

## 🔒 Güvenlik

### Hassas Bilgilerin Korunması

Bu proje aşağıdaki güvenlik önlemlerini içerir:

1. **Konfigürasyon Dosyaları**: Tüm `application.properties` dosyaları `.gitignore`'a eklenmiştir
2. **Example Dosyalar**: Her servis için `.example` dosyaları sağlanmıştır
3. **Environment Variables**: Hassas bilgiler environment variable olarak da yönetilebilir
4. **JWT Secrets**: Production ortamında güçlü, rastgele oluşturulmuş secret'lar kullanın
5. **Database Credentials**: Production veritabanı şifrelerini asla commit etmeyin

### Güvenlik En İyi Uygulamaları

- ✅ Tüm API endpoint'lerinde JWT authentication kullanın
- ✅ HTTPS kullanın (production)
- ✅ Rate limiting uygulayın
- ✅ Input validation yapın
- ✅ SQL injection'a karşı korunun (JPA kullanımı)
- ✅ XSS saldırılarına karşı önlem alın
- ✅ CORS politikalarını doğru yapılandırın
- ✅ Düzenli güvenlik güncellemeleri yapın

## 🤝 Katkıda Bulunma

Katkılarınızı bekliyoruz! Lütfen aşağıdaki adımları izleyin:

1. Fork yapın
2. Feature branch oluşturun (`git checkout -b feature/amazing-feature`)
3. Değişikliklerinizi commit edin (`git commit -m 'feat: Add amazing feature'`)
4. Branch'inizi push edin (`git push origin feature/amazing-feature`)
5. Pull Request oluşturun

### Commit Mesaj Formatı

```
<type>: <subject>

<body>

<footer>
```

**Type değerleri:**
- `feat`: Yeni özellik
- `fix`: Bug fix
- `docs`: Dokümantasyon
- `style`: Kod formatı
- `refactor`: Kod refactoring
- `test`: Test ekleme/düzenleme
- `chore`: Build/config değişiklikleri

## 📄 Lisans

Bu proje MIT lisansı altında lisanslanmıştır.

## 👥 İletişim

Sorularınız veya önerileriniz için issue açabilirsiniz.

## 🙏 Teşekkürler

Bu projeyi geliştirirken kullanılan açık kaynak projelere teşekkürler:
- Spring Framework
- React
- Apache Kafka
- PostgreSQL
- Redis
- Elasticsearch

---

**Not:** Bu proje eğitim ve geliştirme amaçlıdır. Production ortamında kullanmadan önce kapsamlı güvenlik testleri yapılmalıdır.
