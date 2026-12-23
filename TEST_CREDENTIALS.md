# Test Credentials & Features - Quick Guide

## 🎯 Test All Credentials Immediately

### Test 1: Email / SMTP (Gmail) ⏱️ 5 minutes

**What to do:**
1. Go to http://localhost:5173
2. Click on **"Forgot Password"** link
3. Enter: **prashanthrao115@gmail.com**
4. Click "Send Reset Link"

**What to expect:**
- Email received in inbox
- Subject: "Password Reset Link"
- Link format: http://localhost:5173/auth/reset-password?token=...

**If it works:** ✅ Email is configured correctly
**If it fails:** 🔴 Check MAIL_HOST, MAIL_USERNAME, MAIL_PASSWORD in .env

---

### Test 2: Razorpay Payment 🏪 10 minutes

**Prerequisites:**
- Create a test user/seller account
- Add a product to sell
- Create an order

**What to do:**
1. Go to http://localhost:5173
2. Create order
3. Click "Pay with Razorpay"
4. Razorpay modal should open

**Test Card Details (Use these):**
```
Card Number: 4111 1111 1111 1111
Expiry: Any future date (e.g., 12/25)
CVV: Any 3 digits (e.g., 123)
OTP: 123456
```

**What to expect:**
- Razorpay modal opens
- Payment completes successfully
- Order status changes to "PAID"
- Webhook processes payment
- Invoice generated

**If it works:** ✅ Razorpay is configured correctly
**If it fails:** 🔴 Check RAZORPAY_API_KEY, RAZORPAY_API_SECRET in .env

---

### Test 3: Google Gemini AI Chatbot 🤖 5 minutes

**What to do:**
1. Go to http://localhost:5173
2. Look for chatbot icon (usually bottom-right)
3. Click to open chatbot
4. Ask a question like: "What products do you have?"

**What to expect:**
- Chatbot responds with AI-generated answer
- Response relates to your question
- Takes 2-5 seconds to respond

**If it works:** ✅ Gemini API is configured correctly
**If it fails:** 🔴 Check GEMINI_API_KEY in .env

---

### Test 4: Database Connection 🗄️ 2 minutes

**What to do:**
1. Check backend logs at http://localhost:5000
2. Look for connection message

**What to expect:**
```
Connected to MySQL database: nehapos
User: root
Host: localhost:3306
```

**If it works:** ✅ Database is connected correctly
**If it fails:** 🔴 Check DB_HOST, DB_USERNAME, DB_PASSWORD in .env

---

### Test 5: JWT Authentication 🔐 5 minutes

**What to do:**
1. Login to http://localhost:5173
2. Open browser DevTools (F12)
3. Go to Application → Local Storage
4. Look for "jwt" key

**What to expect:**
```
Key: jwt
Value: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
(Long string starting with eyJ)
```

**To verify it's valid:**
```javascript
// In browser console, paste this:
const jwt = localStorage.getItem('jwt');
const decoded = JSON.parse(atob(jwt.split('.')[1]));
console.log(decoded);
// Should show: {sub: "your-username", exp: 1704067200, ...}
```

**If it works:** ✅ JWT is configured correctly
**If it fails:** 🔴 Check JWT_SECRET in .env

---

### Test 6: CORS Configuration 🔀 2 minutes

**What to do:**
1. Open browser DevTools (F12)
2. Go to Network tab
3. Make any API request from frontend
4. Click on request, go to Headers tab

**What to expect:**
```
Response Headers:
Access-Control-Allow-Origin: http://localhost:5173
Access-Control-Allow-Methods: GET, POST, PUT, DELETE, ...
```

**If it works:** ✅ CORS is configured correctly
**If it fails:** 🔴 Check CORS_ALLOWED_ORIGINS in .env

---

## 📋 Quick Test Checklist

| Feature | Test | Expected | Status |
|---------|------|----------|--------|
| **Email** | Send password reset | Email received | ⏳ |
| **Razorpay** | Make test payment | Payment completes | ⏳ |
| **Gemini AI** | Ask chatbot | Gets response | ⏳ |
| **Database** | Check logs | Connected | ⏳ |
| **JWT** | Check localStorage | Token present | ⏳ |
| **CORS** | Check headers | Allows localhost:5173 | ⏳ |

---

## 🚨 If Something Fails

### Email Not Working

**Step 1:** Verify Gmail App Password
```
1. Go to: https://myaccount.google.com/security
2. Look for "App passwords"
3. Should show entry for "Mail" and "Windows Computer"
4. The 16-character password in .env should match
```

**Step 2:** Check .env file
```
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=prashanthrao115@gmail.com
MAIL_PASSWORD=chinnushwetha725991
```

**Step 3:** Check backend logs
```
If error shows: "Authentication failed"
→ Check MAIL_PASSWORD (copy carefully, no spaces)

If error shows: "Connection refused"
→ Check MAIL_HOST and MAIL_PORT
```

---

### Razorpay Not Working

**Step 1:** Verify test keys are correct
```
Go to: https://dashboard.razorpay.com/
Settings → API Keys
Copy exactly: Key ID and Key Secret
Paste into .env file
Make sure no extra spaces
```

**Step 2:** Check webhook secret
```
Should be: 6NZLrAWjmwOMifm6kKWYaWMqwT76_BguMad4nyVZ_S4
(This was generated for you)
```

**Step 3:** Restart backend
```
1. Stop backend process
2. Start again: mvn spring-boot:run
3. Try payment again
```

---

### Gemini Not Working

**Step 1:** Verify API key is correct
```
In .env should be:
GEMINI_API_KEY=AQ.AbRNRLJNTNAP-9qeQ8Pyb6-1RCPNqWux9h7lHDufflTIqNnlKQ

Go to: https://ai.google.dev/
Check if same key shows in dashboard
```

**Step 2:** Check if API is enabled
```
1. Go to: https://console.cloud.google.com/
2. Find project
3. Enable "Generative AI API"
4. Check if quotas are available
```

---

### Database Not Connecting

**Step 1:** Verify MySQL is running
```bash
# Check if MySQL service is running
# Windows: Services (services.msc) → MySQL
# Should be "Running" status
```

**Step 2:** Test connection manually
```bash
# From command line:
mysql -h localhost -u root -p
# When prompted, enter: prashanth
# If you see: mysql>
# → Connection works ✅
```

**Step 3:** Check .env
```
DB_HOST=localhost
DB_PORT=3306
DB_USERNAME=root
DB_PASSWORD=prashanth
DB_NAME=nehapos
```

---

## ✅ All Tests Passed?

If all 6 tests pass:

1. **Commit changes:**
   ```bash
   cd z\ pos-source-code
   git add .
   git commit -m "Setup: Configure all API keys and credentials"
   ```

2. **Document completion:**
   ```bash
   # Create a file showing all tests passed
   echo "✅ All credentials verified" > CREDENTIALS_VERIFIED.txt
   ```

3. **Next steps:**
   - Run full order flow with payment
   - Test all features end-to-end
   - Prepare for production deployment

---

## 🎯 Test Order

**Recommended order to test:**

1. **First:** Database (slowest, most critical)
2. **Second:** JWT Auth (required for everything else)
3. **Third:** Email (useful for password reset)
4. **Fourth:** Razorpay (payments are important)
5. **Fifth:** Gemini AI (nice-to-have feature)
6. **Sixth:** CORS (should be automatic if others work)

---

## 📞 Still Having Issues?

**Check these files:**
- Backend logs: `pos-backend/logs/`
- Frontend console: Browser F12 → Console tab
- .env file: Exact path: `pos-backend/.env`
- Application.yml: `pos-backend/src/main/resources/application.yml`

**Common mistakes:**
- Extra spaces in passwords
- Wrong email address
- Copied API key incorrectly
- MySQL not running
- Port 5000 or 5173 already in use

---

## 🎉 Success Indicators

After testing, you should see:

✅ Email received for password reset
✅ Razorpay payment modal opens
✅ AI chatbot responds
✅ No 401 or 403 errors
✅ No CORS errors in console
✅ Database shows connected

---

**Start testing now!** Pick Test 1 (Email) and let me know results.
