# 🚀 RENDER DEPLOYMENT - FINAL SETUP

**Everything is ready. Here's what to do NOW:**

---

## ✅ WHAT'S READY

Your GitHub repo is live: https://github.com/nehaj-24/-pos-system

All these variables are pre-generated and ready to copy-paste:

| Group | Count | Status |
|-------|-------|--------|
| Database | 5 | ⚠️ You need credentials |
| Server | 2 | ✅ Ready |
| JWT | 2 | ✅ Ready |
| Frontend URLs | 3 | ⏸️ After Phase 3 |
| Razorpay | 3 | ✅ Ready |
| Gemini | 2 | ✅ Ready |
| Email | 3 | ⚠️ Gmail app password needed |

---

## 📋 WHAT YOU NEED TO PROVIDE

### 1. MySQL Database Credentials

You need to set up a MySQL database first. Choose ONE:

#### Option A: PlanetScale (Easiest, FREE)
1. Go: https://planetscale.com
2. Sign up (free)
3. Create database → name: `nehapos_shops`
4. Run: `schema.sql` (file in your repo)
5. Get connection string: Dashboard → Database → Connections
6. Extract:
   ```
   DB_HOST = [hostname]
   DB_USERNAME = [username]
   DB_PASSWORD = [password]
   ```

#### Option B: AWS RDS (Free tier 12 months)
1. Go: https://aws.amazon.com/rds
2. Create MySQL database
3. Create database: `nehapos_shops`
4. Run: `schema.sql`
5. Get endpoint and credentials

#### Option C: Local/Docker MySQL
1. Have MySQL running
2. Create database: `nehapos_shops`
3. Run: `schema.sql`
4. Get: host, user, password

**PROVIDE:**
```
DB_HOST = ?
DB_USERNAME = ?
DB_PASSWORD = ?
```

---

### 2. Gmail App Password

For email functionality (password resets, notifications):

1. Go: https://myaccount.google.com/security
2. Enable 2FA if not already enabled
3. Find: "App passwords" section
4. Select: Mail + Windows Computer
5. Generate password → 16 characters like: `xxxx xxxx xxxx xxxx`
6. Copy and save

**PROVIDE:**
```
MAIL_PASSWORD = ?
```

---

## 🎯 RENDER SETUP (Step-by-step)

### STEP 1: Create Render Account
1. Go: https://render.com
2. Click: Sign up with GitHub
3. Authorize Render to access your GitHub
4. Grant access to `-pos-system` repo
5. Done ✅

### STEP 2: Create Web Service
1. Dashboard → "New +" → "Web Service"
2. Find repo: `nehaj-24/-pos-system`
3. Click: "Connect"
4. Configure:
   - Name: `pos-backend`
   - Runtime: Docker (auto-detected)
   - Region: (default)
   - Plan: Free
5. Click: "Create Web Service"
6. Wait 1-2 min for initial build

### STEP 3: Add 20 Environment Variables ⭐ MAIN STEP

Go to: Web Service → Environment tab → Add these 20:

**Copy the KEY and VALUE exactly**

#### DATABASE (5 vars - YOU PROVIDE)
```
KEY: DB_HOST
VALUE: [your database host]

KEY: DB_PORT
VALUE: 3306

KEY: DB_NAME
VALUE: nehapos_shops

KEY: DB_USERNAME
VALUE: [your database user]

KEY: DB_PASSWORD
VALUE: [your database password]
```

#### SERVER (2 vars - COPY EXACTLY)
```
KEY: PORT
VALUE: 5000

KEY: SPRING_PROFILES_ACTIVE
VALUE: prod
```

#### JWT (2 vars - COPY EXACTLY)
```
KEY: JWT_SECRET
VALUE: 7f8a9c2e1d4b6f3a9e2c5d8a1b4c7f0e9d2a5c8b1e4f7a0d3c6f9a2e5b8c1d4f

KEY: JWT_EXPIRATION_MS
VALUE: 86400000
```

#### FRONTEND (3 vars - USE PLACEHOLDER NOW, UPDATE LATER)
```
KEY: FRONTEND_URL
VALUE: https://pos-frontend-abc123.onrender.com

KEY: FRONTEND_RESET_URL
VALUE: https://pos-frontend-abc123.onrender.com/auth/reset-password?token=

KEY: CORS_ALLOWED_ORIGINS
VALUE: https://pos-frontend-abc123.onrender.com
```
*(You'll replace this with actual frontend URL in Phase 4)*

#### RAZORPAY (3 vars - COPY EXACTLY)
```
KEY: RAZORPAY_API_KEY
VALUE: rzp_test_TixyEprSNfs4Y9

KEY: RAZORPAY_API_SECRET
VALUE: XE3W9O2luow7ubc22uueUHRD

KEY: RAZORPAY_WEBHOOK_SECRET
VALUE: 9e3c5a7f1b4d8e2a6c9f0d3e7a1c5b8f2e4a9c6d1f3b7a0e2d5c8f1a4e7b0d9c
```

#### GEMINI (2 vars - COPY EXACTLY)
```
KEY: GEMINI_API_KEY
VALUE: AQ.AbRNRLJNTNAP-9qeQ8Pyb6-1RCPNqWux9h7lHDufflTIqNnlKQ

KEY: GEMINI_MODEL
VALUE: gemini-1.5-flash
```

#### EMAIL (3 vars - MIXED)
```
KEY: MAIL_HOST
VALUE: smtp.gmail.com

KEY: MAIL_PORT
VALUE: 587

KEY: MAIL_USERNAME
VALUE: prashanthrao115@gmail.com

KEY: MAIL_PASSWORD
VALUE: [your 16-char Gmail app password]
```

### STEP 4: Save & Deploy
1. Click: "Save" button (bottom right)
2. Render starts auto-deploy (2-3 min)
3. Wait for logs to show: `Application started successfully`
4. Note your backend URL: will show in dashboard (e.g., `https://pos-backend-abc123.onrender.com`)

✅ Backend is live!

---

## 🎨 STEP 5: Deploy Frontend

### Create Static Site
1. Dashboard → "New +" → "Static Site"
2. Find repo: `nehaj-24/-pos-system`
3. Click: "Connect"
4. Configure:
   - Name: `pos-frontend`
   - Build Command: `cd pos-frontend-vite && npm install && npm run build`
   - Publish Directory: `pos-frontend-vite/dist`
5. Click: "Create Static Site"

### Add Environment Variable
1. Go to: Environment tab
2. Add:
   ```
   KEY: VITE_API_BASE_URL
   VALUE: https://pos-backend-abc123.onrender.com
   (Use your actual backend URL from Step 4)
   ```
3. Click: Save

### Wait for Deploy
1. Render builds frontend (3-5 min)
2. Wait for: "Build successful"
3. Note your frontend URL: (e.g., `https://pos-frontend-abc123.onrender.com`)

✅ Frontend is live!

---

## 🔄 STEP 6: Update Backend with Frontend URL

Go back to Web Service and update 3 variables:

```
FRONTEND_URL = [your frontend URL from Step 5]
FRONTEND_RESET_URL = [your frontend URL]/auth/reset-password?token=
CORS_ALLOWED_ORIGINS = [your frontend URL]
```

Render auto-redeploys (2-3 min).

---

## ✅ STEP 7: TEST

### Test Frontend
1. Open: `https://pos-frontend-abc123.onrender.com`
2. Should see login page
3. No errors in console (F12 → Console)

### Test Backend
1. Try login with test credentials
2. Check Network tab (F12)
3. Should see requests to backend URL
4. No CORS errors

### Test Razorpay Webhook
1. Go: https://dashboard.razorpay.com/app/webhooks
2. Add webhook:
   - URL: `https://pos-backend-abc123.onrender.com/api/payments/razorpay-webhook`
   - Events: payment.authorized, payment.failed, payment.captured
   - Secret: (use your RAZORPAY_WEBHOOK_SECRET)
3. Save and test

---

## 🎉 DEPLOYMENT COMPLETE

**Your live URLs:**
- Frontend: `https://pos-frontend-abc123.onrender.com`
- Backend: `https://pos-backend-abc123.onrender.com`
- GitHub: `https://github.com/nehaj-24/-pos-system`

**What's working:**
✅ React frontend on static hosting (always-on)
✅ Spring Boot backend on Docker (sleeps after 15 min on free tier)
✅ MySQL database (external, your data)
✅ Razorpay payments (webhook configured)
✅ Gmail email (password resets, notifications)
✅ Gemini AI integration
✅ JWT authentication
✅ CORS configured correctly

**Cost:** FREE tier (no charges)

---

## ⚠️ TROUBLESHOOTING

### Backend not starting?
- Check "Logs" tab in Web Service
- Usually: DB credentials wrong or DB not reachable
- Verify: DB_HOST, DB_USERNAME, DB_PASSWORD

### Frontend build failing?
- Check "Build Logs" in Static Site
- Verify: VITE_API_BASE_URL is correct backend URL
- Run locally: `cd pos-frontend-vite && npm run build`

### CORS errors?
- Wait until Step 6 (backend needs frontend URL)
- Verify: CORS_ALLOWED_ORIGINS matches frontend URL exactly

### Payments not working?
- Check Razorpay API keys are correct (test keys: rzp_test_*)
- Verify: Webhook configured in Razorpay dashboard
- Check backend logs

---

## 🚀 READY?

**What you need to do NOW:**

1. ✅ Set up MySQL database (choose PlanetScale/AWS RDS/other)
2. ✅ Run schema.sql on database
3. ✅ Get Gmail app password
4. ✅ Collect: DB_HOST, DB_USERNAME, DB_PASSWORD, MAIL_PASSWORD
5. ✅ Follow the 7 steps above in Render

**When ready, provide:**
- MySQL credentials (DB_HOST, DB_USERNAME, DB_PASSWORD)
- Gmail app password

Then I can verify everything is set up correctly!

---

**Questions or stuck?** Check RENDER_ENV_READY_TO_PASTE.txt or DEPLOYMENT_CHECKLIST_NOW.md in your repo for more details.
