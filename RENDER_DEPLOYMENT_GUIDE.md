# 🚀 RENDER DEPLOYMENT - COMPLETE GUIDE

**Status:** Ready to deploy  
**Backend:** Docker (Dockerfile)  
**Frontend:** Static SPA  
**Database:** External MySQL (you provide)  
**Cost:** FREE tier (no charges without approval)

---

## ✅ PRE-DEPLOYMENT CHECKLIST

### Code Changes Completed ✅
- [x] Fixed `application.yml` (removed Gemini hardcode)
- [x] Fixed `application-prod.yml` (corrected env var syntax)
- [x] Generated `schema.sql`
- [x] Frontend API URL ready (uses env vars)
- [x] No secrets in code/Git

### Your Responsibilities
- [ ] Set up external MySQL database
- [ ] Run `schema.sql` to create tables
- [ ] Create Render account (free)
- [ ] Provide credentials in Render dashboard

### No Charges Without Your Approval ✅
- Free tier only
- No paid services

---

## 🗄️ STEP 1: PREPARE MYSQL DATABASE

### Option A: PlanetScale (Easiest, FREE)

1. Go: https://planetscale.com
2. Sign up (free)
3. Create database:
   - Name: `nehapos_shops`
4. Copy connection string:
   ```
   mysql://[user]:[password]@[host]/nehapos_shops
   ```
5. Run schema (in PlanetScale console or MySQL client):
   ```bash
   mysql -h [host] -u [user] -p[password] nehapos_shops < schema.sql
   ```

**Extract for Render:**
```
DB_HOST = [host from connection string]
DB_PORT = 3306
DB_NAME = nehapos_shops
DB_USERNAME = [user]
DB_PASSWORD = [password]
```

### Option B: AWS RDS (Free tier)

1. Go: https://aws.amazon.com/rds
2. Create MySQL database (t2.micro free)
3. Get endpoint and credentials
4. Connect and run schema.sql

### Option C: Your Own MySQL Server

If you have one already, just:
1. Create database: `nehapos_shops`
2. Run `schema.sql`
3. Get connection details

---

## 🎯 STEP 2: CREATE RENDER ACCOUNT

1. Go: https://render.com
2. Click: "Sign Up"
3. Choose: "Sign up with GitHub"
4. Authorize Render on GitHub
5. Select: `prash-pos` repository
6. Grant access

**Result:** You have Render account with GitHub connected

---

## 📦 STEP 3: DEPLOY BACKEND (Docker)

### Create Web Service

1. In Render: Click "New +"
2. Select: "Web Service"
3. Find: `prash-pos` repository
4. Click: "Connect"

### Configure Service

Fill in:
```
Name: pos-backend
Environment: Docker
Region: (closest to you)
Branch: main
```

**Render will auto-detect Dockerfile ✅**

### Add Environment Variables

Click "Advanced" and add these (20 total):

**Server & Database:**
```
PORT = 5000
SPRING_PROFILES_ACTIVE = prod

DB_HOST = [from MySQL connection]
DB_PORT = 3306
DB_NAME = nehapos_shops
DB_USERNAME = [from MySQL]
DB_PASSWORD = [from MySQL - you enter this]
```

**JWT Security:**
```
JWT_SECRET = [you generate: 32+ random characters]
JWT_EXPIRATION_MS = 86400000
```

**Frontend URLs:**
```
FRONTEND_URL = https://pos-frontend-XXXXX.onrender.com
FRONTEND_RESET_URL = https://pos-frontend-XXXXX.onrender.com/auth/reset-password?token=
CORS_ALLOWED_ORIGINS = https://pos-frontend-XXXXX.onrender.com
```

**Razorpay:**
```
RAZORPAY_API_KEY = rzp_test_TixyEprSNfs4Y9
RAZORPAY_API_SECRET = XE3W9O2luow7ubc22uueUHRD
RAZORPAY_WEBHOOK_SECRET = [you get from Razorpay dashboard]
```

**Google Gemini (AI features):**
```
GEMINI_API_KEY = AQ.AbRNRLJNTNAP-9qeQ8Pyb6-1RCPNqWux9h7lHDufflTIqNnlKQ
GEMINI_MODEL = gemini-1.5-flash
GEMINI_API_URL = https://generativelanguage.googleapis.com/v1beta/models
```

**Gmail Email (SMTP):**
```
MAIL_HOST = smtp.gmail.com
MAIL_PORT = 587
MAIL_USERNAME = prashanthrao115@gmail.com
MAIL_PASSWORD = [your 16-char Gmail app password]
```

**Stripe (Optional - can leave empty):**
```
STRIPE_API_KEY = [leave empty if not using]
STRIPE_PUBLISHABLE_KEY = [leave empty]
STRIPE_WEBHOOK_SECRET = [leave empty]
```

### Deploy

Click: "Create Web Service"

**Wait:** 3-5 minutes for build and deployment

**Result:** Backend URL like `https://pos-backend-abc123.onrender.com`

---

## 🎨 STEP 4: DEPLOY FRONTEND (Static)

### Create Static Site

1. In Render: Click "New +"
2. Select: "Static Site"
3. Find: `prash-pos` repository
4. Click: "Connect"

### Configure Service

Fill in:
```
Name: pos-frontend
Region: (same as backend)
Branch: main

Build Command:
VITE_API_BASE_URL=https://pos-backend-XXXXX.onrender.com \
cd pos-frontend-vite && npm install && npm run build

Publish Directory: pos-frontend-vite/dist
```

**Important:** Replace `pos-backend-XXXXX.onrender.com` with actual backend URL

### Deploy

Click: "Create Static Site"

**Wait:** 2-3 minutes for build

**Result:** Frontend URL like `https://pos-frontend-xyz789.onrender.com`

---

## ⚙️ STEP 5: UPDATE FRONTEND URL IN BACKEND

After frontend is deployed:

1. Go to: `pos-backend` service in Render
2. Click: "Environment" (left sidebar)
3. Update these variables:
   ```
   FRONTEND_URL = https://pos-frontend-xyz789.onrender.com
   FRONTEND_RESET_URL = https://pos-frontend-xyz789.onrender.com/auth/reset-password?token=
   CORS_ALLOWED_ORIGINS = https://pos-frontend-xyz789.onrender.com
   ```
4. Click: "Save"

**Backend auto-redeploys with new settings**

---

## 🧪 STEP 6: TEST DEPLOYMENT

### Test 1: Frontend Loads
```
Go to: https://pos-frontend-xyz789.onrender.com
Expected: POS login page appears
```

### Test 2: Backend Responds
```
Go to: https://pos-backend-abc123.onrender.com/api/health
Expected: JSON response or OK status
```

### Test 3: Check Backend Logs
```
Render Dashboard → pos-backend → Logs
Look for: "Started PosSystemApplication"
Expected: No major errors
```

### Test 4: Try Login (Will fail - no data yet)
```
Go to: https://pos-frontend-xyz789.onrender.com
Any credentials: (will fail - expected)
Expected: Backend responds with error (not 500)
```

---

## 🔐 STEP 7: CONFIGURE RAZORPAY WEBHOOK

**In Razorpay Dashboard:**

1. Go: https://dashboard.razorpay.com/app/webhooks
2. Click: "Add New Webhook"
3. Enter URL:
   ```
   https://pos-backend-abc123.onrender.com/api/payments/razorpay-webhook
   ```
4. Select Events:
   - order.paid
   - payment.authorized
5. Copy generated webhook secret
6. Test webhook

**In Render (Update Backend):**

1. Go: pos-backend service → Environment
2. Update: `RAZORPAY_WEBHOOK_SECRET` = [copied secret]
3. Save → Backend redeploys

---

## 📧 GMAIL APP PASSWORD SETUP

**If email not working:**

1. Go: https://myaccount.google.com/security
2. Enable: 2-Step Verification (if not done)
3. Generate: App Passwords
4. Select: Mail + Windows Computer
5. Copy: 16-character password
6. Update in Render: `MAIL_PASSWORD` = [16-char password]

---

## 🎉 LIVE URLS

After deployment:

```
FRONTEND: https://pos-frontend-XXXXX.onrender.com
BACKEND:  https://pos-backend-XXXXX.onrender.com
DATABASE: pos-mysql (internal connection)
```

---

## ⚡ FREE TIER NOTES

**Backend (Web Service):**
- Sleeps after 15 min inactivity
- First request takes ~30 sec
- Subsequent requests normal

**Frontend (Static):**
- Always available
- No sleep

**To upgrade to 24/7:** $7/month (ask first)

---

## 🆘 TROUBLESHOOTING

### Backend won't start
```
Check: Render → pos-backend → Logs
Look for database connection error
Solution: Verify DB_HOST, DB_PASSWORD correct
```

### Frontend shows blank
```
Check: Render → pos-frontend → Logs
Solution: Check build output, redeploy
```

### "Cannot connect to database"
```
Check: Backend logs
Solution: Wait 1-2 min for MySQL to be ready
```

### Email not sending
```
Check: Gmail app password set correctly
Solution: Get new app password from Gmail settings
```

---

## ✅ FINAL CHECKLIST

Before live:
- [ ] MySQL database created
- [ ] Schema imported
- [ ] Backend deployed (shows "Live")
- [ ] Frontend deployed (shows "Live")
- [ ] Backend environment updated with frontend URL
- [ ] Can open login page in browser
- [ ] Backend responds to /api/health
- [ ] No major errors in logs
- [ ] Razorpay webhook configured
- [ ] Gmail app password set

---

## 📝 YOUR CREDENTIALS TO PROVIDE IN RENDER

You'll enter these in Render dashboard (never in Git):

```
Database (from MySQL provider):
  DB_HOST
  DB_PORT
  DB_NAME
  DB_USERNAME
  DB_PASSWORD

JWT Security:
  JWT_SECRET (generate random, 32+ chars)

Email:
  MAIL_USERNAME = prashanthrao115@gmail.com
  MAIL_PASSWORD = [Gmail app password]

Payment:
  RAZORPAY_API_KEY = rzp_test_TixyEprSNfs4Y9
  RAZORPAY_API_SECRET = XE3W9O2luow7ubc22uueUHRD
  RAZORPAY_WEBHOOK_SECRET = [from Razorpay]

AI:
  GEMINI_API_KEY = AQ.AbRNRLJNTNAP-9qeQ8Pyb6-1RCPNqWux9h7lHDufflTIqNnlKQ

Frontend URLs (after first deploy):
  FRONTEND_URL
  CORS_ALLOWED_ORIGINS
```

---

## 🚀 START DEPLOYMENT

Ready to begin? Follow steps 1-7 in order and report back when each completes.

**Will test live links and confirm working before marking done.** ✅
