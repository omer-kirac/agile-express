function switchTab(tab) {
    // Tab butonlarını güncelle
    document.querySelectorAll('.tab-btn').forEach(btn => {
        btn.classList.remove('active');
    });
    document.querySelector(`.tab-btn[onclick*="${tab}"]`).classList.add('active');

    // Form görünürlüğünü güncelle
    document.querySelectorAll('.login-form').forEach(form => {
        form.classList.remove('active');
    });
    document.getElementById(`${tab}-form`).classList.add('active');
}

async function ldapLogin() {
    const uid = document.getElementById('uid').value;
    const password = document.getElementById('password').value;

    if (!uid || !password) {
        alert('Lütfen tüm alanları doldurun');
        return;
    }

    try {
        const response = await fetch('/auth/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                uid: uid,
                password: password
            })
        });

        const data = await response.json();

        if (response.ok) {
            // Token'ı localStorage'a kaydet
            localStorage.setItem('token', data.token);
            
            // Başarılı giriş mesajı
            alert('Giriş başarılı!');
            
            // Ana sayfaya yönlendir (gerekirse değiştirin)
            window.location.href = '/dashboard';
        } else {
            alert(data.message || 'Giriş başarısız');
        }
    } catch (error) {
        console.error('Giriş hatası:', error);
        alert('Bir hata oluştu. Lütfen tekrar deneyin.');
    }
} 