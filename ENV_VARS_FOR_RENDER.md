# 🔧 20 ENVIRONMENT VARIABLES FOR RENDER

**Instructions:**
1. Go to Render dashboard
2. Open your Web Service (pos-backend)
3. Go to "Environment" tab
4. Add each variable below (copy the KEY and VALUE exactly)
5. After adding all 20, Render will auto-deploy

---

## ✅ COPY & PASTE THESE 20 VARIABLES

### GROUP 1: DATABASE (5 variables)
**Replace [brackets] with YOUR values from MySQL provider**

```
KEY: DB_HOST
VALUE: [your database hostname/endpoint - e.g., aws.connect.psdb.cloud or localhost]

KEY: DB_PORT
VALUE: 3306

KEY: DB_NAME
VALUE: nehapos_shops

KEY: DB_USERNAME
VALUE: [your database username - e.g., root or admin]

KEY: DB_PASSWORD
VALUE: [your database password]
```

**Where to get these:**
- If using **PlanetScale**: Dashboard → Database → Connection string
  - Format: `mysql://username:password@hostname/dbname`
  - Extract: DB_HOST=hostname, DB_USERNAME=username, DB_PASSWORD=password
- If using **AWS RDS**: RDS Dashboard → Databases → Your DB → Endpoint
- If using **local MySQL**: localhost, 3306, your credentials

---

### GROUP 2: SERVER CONFIG (2 variables)
**Copy exactly as-is (no changes needed)**

```
KEY: PORT
VALUE: 5000

KEY: SPRING_PROFILES_ACTIVE
VALUE: prod
```

---

### GROUP 3: JWT SECURITY (2 variables)
**Generate random strings or use the placeholders**

```
KEY: JWT_SECRET
VALUE: your_secure_random_string_32_characters_minimum_abcdef123456789
(Generate a 32+ character random string. Options:
  - https://www.random.org/strings/ (set to 32 chars, letters+numbers)
  - Or use: aB1cD2eF3gH4iJ5kL6mN7oP8qR9sT0uV)

KEY: JWT_EXPIRATION_MS
VALUE: 86400000
```

**What is this?**
- JWT_SECRET: Encrypts login tokens (must be random & secure)
- JWT_EXPIRATION_MS: Token expires after 24 hours (86400000 ms = 1 day)

---

### GROUP 4: FRONTEND & CORS (3 variables)
**You'll set these AFTER frontend deploys (see Phase 4)**

For now, use placeholders:

```
KEY: FRONTEND_URL
VALUE: https://pos-frontend-abc123.onrender.com
(Replace with your actual frontend URL after Phase 3)

KEY: FRONTEND_RESET_URL
VALUE: https://pos-frontend-abc123.onrender.com/auth/reset-password?token=
(Replace with your actual frontend URL after Phase 3)

KEY: CORS_ALLOWED_ORIGINS
VALUE: https://pos-frontend-abc123.onrender.com
(Replace with your actual frontend URL after Phase 3)
```

**How to find your frontend URL:**
- After deploying Static Site in Phase 3
- Render dashboard → Static Sites → pos-frontend → URL at top
- Copy and paste here

---

### GROUP 5: RAZORPAY PAYMENTS (3 variables)
**You provided these - copy exactly**

```
KEY: RAZORPAY_API_KEY
VALUE: rzp_test_TixyEprSNfs4Y9

KEY: RAZORPAY_API_SECRET
VALUE: XE3W9O2luow7ubc22uueUHRD

KEY: RAZORPAY_WEBHOOK_SECRET
VALUE: your_webhook_secret_32_chars_minimum_xyz123abc456def789
(Generate random 32+ char string, e.g., from https://www.random.org/strings/)
```

**What is this?**
- RAZORPAY_API_KEY & SECRET: For processing payments
- RAZORPAY_WEBHOOK_SECRET: For verifying payment updates from Razorpay

---

### GROUP 6: GEMINI AI (2 variables)
**You provided these - copy exactly**

```
KEY: GEMINI_API_KEY
VALUE: AQ.AbRNRLJNTNAP-9qeQ8Pyb6-1RCPNqWux9h7lHDufflTIqNnlKQ

KEY: GEMINI_MODEL
VALUE: gemini-1.5-flash
```

**What is this?**
- For AI features (product descriptions, recommendations, etc.)

---

### GROUP 7: EMAIL / SMTP (4 variables)
**You provided email - copy these**

```
KEY: MAIL_HOST
VALUE: smtp.gmail.com

KEY: MAIL_PORT
VALUE: 587

KEY: MAIL_USERNAME
VALUE: prashanthrao115@gmail.com

KEY: MAIL_PASSWORD
VALUE: [your 16-character Gmail app password - NOT regular password]
```

**IMPORTANT:** Use Gmail App Password, NOT your regular Gmail password!
- How to get it:
  1. Go: https://myaccount.google.com/security
  2. Find: "App passwords" (requires 2FA enabled)
  3. Create new app password for "Mail" + "Windows Computer"
  4. Copy the 16-character password
  5. Paste here (looks like: `xxxx xxxx xxxx xxxx`)

**What is this?**
- For sending password reset emails, notifications, etc.

---

## 📋 QUICK REFERENCE TABLE

| GROUP | VARIABLE | VALUE | STATUS |
|-------|----------|-------|--------|
| DB | DB_HOST | [your host] | ⬜ Provide |
| DB | DB_PORT | 3306 | ✅ Fixed |
| DB | DB_NAME | nehapos_shops | ✅ Fixed |
| DB | DB_USERNAME | [your user] | ⬜ Provide |
| DB | DB_PASSWORD | [your pass] | ⬜ Provide |
| Server | PORT | 5000 | ✅ Fixed |
| Server | SPRING_PROFILES_ACTIVE | prod | ✅ Fixed |
| JWT | JWT_SECRET | [generate] | ⬜ Generate |
| JWT | JWT_EXPIRATION_MS | 86400000 | ✅ Fixed |
| Frontend | FRONTEND_URL | [after Phase 3] | ⬜ Later |
| Frontend | FRONTEND_RESET_URL | [after Phase 3] | ⬜ Later |
| Frontend | CORS_ALLOWED_ORIGINS | [after Phase 3] | ⬜ Later |
| Razorpay | RAZORPAY_API_KEY | rzp_test_TixyEprSNfs4Y9 | ✅ You provided |
| Razorpay | RAZORPAY_API_SECRET | XE3W9O2luow7ubc22uueUHRD | ✅ You provided |
| Razorpay | RAZORPAY_WEBHOOK_SECRET | [generate] | ⬜ Generate |
| Gemini | GEMINI_API_KEY | AQ.AbRNRLJNTNAP... | ✅ You provided |
| Gemini | GEMINI_MODEL | gemini-1.5-flash | ✅ Fixed |
| Email | MAIL_HOST | smtp.gmail.com | ✅ Fixed |
| Email | MAIL_PORT | 587 | ✅ Fixed |
| Email | MAIL_USERNAME | prashanthrao115@gmail.com | ✅ You provided |
| Email | MAIL_PASSWORD | [app password] | ⬜ Provide |

---

## 🛠️ RENDER DASHBOARD - HOW TO ADD VARIABLES

1. **Login to Render:** https://render.com
2. **Go to Web Service:** Dashboard → Web Services → pos-backend
3. **Go to Environment:** Click "Environment" tab on left
4. **Add each variable:**
   - Click "Add Environment Variable"
   - Paste KEY (left field)
   - Paste VALUE (right field)
   - Repeat 20 times
5. **Save:** Click "Save" button at bottom
6. **Deploy:** Render auto-redeploys with new vars

---

## ✅ WHAT YOU NEED TO DO NOW

1. **Get MySQL credentials** (Phase 1):
   - Set up PlanetScale/AWS RDS/your MySQL
   - Get: DB_HOST, DB_PORT, DB_USERNAME, DB_PASSWORD
   - Run: schema.sql on your database

2. **Generate 2 random strings:**
   - JWT_SECRET: 32+ chars (letters, numbers, special chars)
   - RAZORPAY_WEBHOOK_SECRET: 32+ chars

3. **Get Gmail app password:**
   - https://myaccount.google.com/security
   - Create app password for Gmail
   - Copy 16-char password

4. **Collect from previous steps:**
   - Razorpay keys (you have)
   - Gemini API key (you have)
   - Email username (you have)

5. **Go to Render and add all 20 variables**

---

## 🚨 TROUBLESHOOTING

**Variables not showing in backend logs?**
- Render needs 2-3 minutes to restart with new vars
- Check Service logs to confirm deployment complete

**Backend failing to start?**
- Usually: wrong DB credentials or unreachable DB host
- Check logs in Render: "Logs" tab
- Verify MySQL database is running and accessible

**CORS errors?**
- Wait until Phase 4 (you'll have frontend URL)
- Then update FRONTEND_URL, FRONTEND_RESET_URL, CORS_ALLOWED_ORIGINS

---

## 🎯 NEXT STEPS

1. ✅ You have all info for 15 variables
2. ⬜ You need: MySQL creds, 2 random strings, Gmail app password
3. ⬜ Add all 20 to Render dashboard
4. ⬜ Backend will start automatically
5. ⬜ Deploy frontend (get frontend URL)
6. ⬜ Update 3 frontend URL variables
7. ⬜ Done!

---

**Ready to proceed? Provide:**
- MySQL credentials (host, user, password)
- Gmail app password
- I'll generate the random strings for you

OR

- Just tell me which MySQL provider you're using (PlanetScale/AWS RDS/other)
- I can walk you through that first
