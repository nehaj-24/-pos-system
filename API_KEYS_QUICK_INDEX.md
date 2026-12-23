# 🔑 API Keys & Credentials Quick Index

## 📍 Main Configuration File
**Location:** `pos-backend/.env`

This single file contains ALL your credentials and API keys.

---

## ✅ All Credentials Configured

### Database (MySQL)
```
Host: localhost
Port: 3306
Database: nehapos
Username: root
Password: prashanth
```

### Razorpay Payment Gateway
```
Key ID: rzp_test_TixyEprSNfs4Y9
Key Secret: XE3W9O2luow7ubc22uueUHRD
Webhook Secret: 6NZLrAWjmwOMifm6kKWYaWMqwT76_BguMad4nyVZ_S4
```

### Google Gemini AI
```
API Key: AQ.AbRNRLJNTNAP-9qeQ8Pyb6-1RCPNqWux9h7lHDufflTIqNnlKQ
Model: gemini-1.5-flash
```

### Email (Gmail)
```
Email: prashanthrao115@gmail.com
App Password: chinnushwetha725991
```

### JWT Security
```
Secret: 32-byte cryptographic key (configured)
```

### CORS
```
Allowed: http://localhost:5173
```

---

## 📚 Documentation Files

| File | Purpose | Read Time |
|------|---------|-----------|
| **CREDENTIALS_SETUP.md** | Detailed setup & usage guide | 20 min |
| **TEST_CREDENTIALS.md** | Step-by-step testing guide | 15 min |
| **CREDENTIALS_SUMMARY.txt** | Quick reference & checklist | 5 min |
| **API_KEYS_QUICK_INDEX.md** | This file - quick navigation | 2 min |

---

## 🧪 Quick Tests (Choose One)

**Test Email (5 min)** ➜ `TEST_CREDENTIALS.md` → Test 1
- Send password reset to prashanthrao115@gmail.com

**Test Razorpay (10 min)** ➜ `TEST_CREDENTIALS.md` → Test 2
- Make payment with card: 4111 1111 1111 1111

**Test Gemini (5 min)** ➜ `TEST_CREDENTIALS.md` → Test 3
- Ask chatbot a question

**Test Database (2 min)** ➜ `TEST_CREDENTIALS.md` → Test 4
- Check backend logs

**Test JWT Auth (5 min)** ➜ `TEST_CREDENTIALS.md` → Test 5
- Check localStorage

**Test CORS (2 min)** ➜ `TEST_CREDENTIALS.md` → Test 6
- Check response headers

---

## 🔄 Quick Links

| Item | Link |
|------|------|
| Frontend | http://localhost:5173 |
| Backend API | http://localhost:5000/api |
| Database | localhost:3306 |
| Razorpay Dashboard | https://dashboard.razorpay.com/ |
| Gemini Dashboard | https://ai.google.dev/ |
| Gmail Settings | https://myaccount.google.com/security |

---

## ⚡ Common Tasks

### Add Stripe Keys (Optional)
1. Go to https://dashboard.stripe.com/
2. Get Publishable Key (starts with pk_test_)
3. Get Secret Key (starts with sk_test_)
4. Tell me and I'll add to .env

### Update Database Password
1. Connect to MySQL
2. Change password
3. Update DB_PASSWORD in .env

### Generate New JWT Secret (Production)
```powershell
[Convert]::ToBase64String((1..32 | ForEach-Object {Get-Random -Max 256}))
```

### Test Email
1. Go to http://localhost:5173 → Forgot Password
2. Enter: prashanthrao115@gmail.com
3. Check inbox

### Make Test Payment
1. Create order
2. Click Pay with Razorpay
3. Use card: 4111 1111 1111 1111

---

## 🔐 Security Notes

✅ Protected:
- .env file is in .gitignore (not committed)
- API keys not in code
- Passwords externalized

⚠️ Remember:
- Don't share .env file
- Don't commit to git
- Rotate keys before production

---

## 📊 Current Status

| Item | Status |
|------|--------|
| Configuration | ✅ Complete |
| Database | ✅ Ready |
| Razorpay | ✅ Ready |
| Email | ✅ Ready |
| Gemini | ✅ Ready |
| JWT | ✅ Ready |
| CORS | ✅ Ready |
| Services | ✅ Running |

---

## 🎯 Next Steps

1. **Pick a test** from TEST_CREDENTIALS.md
2. **Run it** (5-10 minutes)
3. **Report results** (working or error)
4. **Continue** with other features

---

## 📞 Need Help?

**If something doesn't work:**

1. Check TEST_CREDENTIALS.md → Troubleshooting section
2. Read CREDENTIALS_SETUP.md for details
3. Verify credentials in .env file
4. Check backend logs for errors

---

**Everything is configured! Start testing now! 🚀**
