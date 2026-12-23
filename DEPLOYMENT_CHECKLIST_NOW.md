# ✅ RENDER DEPLOYMENT - STEP-BY-STEP CHECKLIST

**Repository:** https://github.com/nehaj-24/-pos-system  
**Cost:** FREE (no charges)

---

## 📋 PHASE 1: DATABASE SETUP (5-10 min)

### Step 1.1: Choose MySQL Provider
- **Option 1 (Easiest):** PlanetScale (https://planetscale.com) - FREE tier
- **Option 2:** AWS RDS (https://aws.amazon.com/rds) - 12-month free tier
- **Option 3:** Your own MySQL server

### Step 1.2: Create Database
- Create database named: `nehapos_shops`
- Note down credentials:
  - `DB_HOST` (hostname/endpoint)
  - `DB_PORT` (usually 3306)
  - `DB_USERNAME` (user)
  - `DB_PASSWORD` (password)

### Step 1.3: Import Schema
- Download `schema.sql` from GitHub repo
- Run in your MySQL client:
  ```bash
  mysql -h [DB_HOST] -u [DB_USERNAME] -p[DB_PASSWORD] nehapos_shops < schema.sql
  ```
- Verify: Tables created (15 tables: store, branch, user, product, order_table, etc.)

**Status:** ⬜ [Complete when DB ready]

---

## 🎯 PHASE 2: RENDER SETUP (3-5 min)

### Step 2.1: Create Render Account
1. Go: https://render.com
2. Click: "Sign Up"
3. Choose: "Sign up with GitHub"
4. Authorize Render
5. Grant access to `-pos-system` repository

**Status:** ⬜ [Complete when logged in]

### Step 2.2: Deploy Backend (Web Service)
1. In Render dashboard, click: "New +"
2. Select: "Web Service"
3. Find repo: `nehaj-24/-pos-system`
4. Click: "Connect"
5. Configure:
   - **Name:** `pos-backend`
   - **Environment:** Docker
   - **Region:** (default is fine)
   - **Plan:** Free (default)

6. Click: "Create Web Service"

**Status:** ⬜ [Complete when Web Service is created]

### Step 2.3: Add 20 Environment Variables (5-10 min)

In Render Web Service dashboard, go to "Environment" tab and add:

#### Database (5 vars)
```
DB_HOST = [from your MySQL provider]
DB_PORT = 3306
DB_NAME = nehapos_shops
DB_USERNAME = [from your MySQL provider]
DB_PASSWORD = [from your MySQL provider]
```

#### Server (2 vars)
```
PORT = 5000
SPRING_PROFILES_ACTIVE = prod
```

#### JWT Security (2 vars)
```
JWT_SECRET = [generate 32+ random chars, e.g., use https://www.random.org/strings/]
JWT_EXPIRATION_MS = 86400000
```

#### Frontend URLs (2 vars)
```
FRONTEND_URL = [will be your Render frontend URL, e.g., https://pos-frontend-abc123.onrender.com]
FRONTEND_RESET_URL = [will be: https://pos-frontend-abc123.onrender.com/auth/reset-password?token=]
CORS_ALLOWED_ORIGINS = [will be: https://pos-frontend-abc123.onrender.com]
```

#### Razorpay (3 vars - YOU PROVIDED)
```
RAZORPAY_API_KEY = rzp_test_TixyEprSNfs4Y9
RAZORPAY_API_SECRET = XE3W9O2luow7ubc22uueUHRD
RAZORPAY_WEBHOOK_SECRET = [generate random string, 32+ chars]
```

#### Gemini AI (2 vars - YOU PROVIDED)
```
GEMINI_API_KEY = AQ.AbRNRLJNTNAP-9qeQ8Pyb6-1RCPNqWux9h7lHDufflTIqNnlKQ
GEMINI_MODEL = gemini-1.5-flash
```

#### Email (4 vars)
```
MAIL_HOST = smtp.gmail.com
MAIL_PORT = 587
MAIL_USERNAME = prashanthrao115@gmail.com
MAIL_PASSWORD = [your 16-char Gmail app password - NOT regular password]
```

**Status:** ⬜ [Complete when all 20 vars added]

### Step 2.4: Deploy Backend
1. After adding all env vars, Render will auto-deploy
2. Wait for logs to show: `Application started successfully` or `Started MainApplication`
3. Note your backend URL (will look like: `https://pos-backend-abc123.onrender.com`)

**Status:** ⬜ [Complete when backend is live]

---

## 🎨 PHASE 3: DEPLOY FRONTEND (Static Site) (3-5 min)

### Step 3.1: Create Static Site
1. In Render dashboard, click: "New +"
2. Select: "Static Site"
3. Find repo: `nehaj-24/-pos-system`
4. Click: "Connect"
5. Configure:
   - **Name:** `pos-frontend`
   - **Build Command:** `cd pos-frontend-vite && npm install && npm run build`
   - **Publish Directory:** `pos-frontend-vite/dist`

### Step 3.2: Add Environment Variable
1. Go to "Environment" tab
2. Add one variable:
   ```
   VITE_API_BASE_URL = [your backend URL from Step 2.4, e.g., https://pos-backend-abc123.onrender.com]
   ```

3. Click: "Create Static Site"
4. Wait for build to complete (3-5 min)
5. Note your frontend URL (will look like: `https://pos-frontend-abc123.onrender.com`)

**Status:** ⬜ [Complete when frontend is live]

---

## 🔄 PHASE 4: UPDATE BACKEND ENV VARS (1 min)

Go back to backend Web Service and update:

```
FRONTEND_URL = [your frontend URL from Phase 3.2]
FRONTEND_RESET_URL = [your frontend URL]/auth/reset-password?token=
CORS_ALLOWED_ORIGINS = [your frontend URL]
```

Render will auto-redeploy the backend.

**Status:** ⬜ [Complete when redeployed]

---

## ✅ PHASE 5: TEST LIVE DEPLOYMENT (5 min)

### Test 5.1: Frontend Loads
1. Go to your frontend URL (e.g., `https://pos-frontend-abc123.onrender.com`)
2. Should see login page (no errors)

**Status:** ⬜ [Frontend loads]

### Test 5.2: Backend Responds
1. Open browser console (F12)
2. Go to Network tab
3. Try logging in with test credentials
4. Should see network requests to your backend URL
5. No CORS errors, no 404s

**Status:** ⬜ [Backend responds]

### Test 5.3: Razorpay Webhook
1. After deployment, configure Razorpay webhook:
   - Go: https://dashboard.razorpay.com/app/webhooks
   - Add webhook URL: `[backend URL]/api/payments/razorpay-webhook`
   - Select events: `payment.authorized`, `payment.failed`, `payment.captured`
   - Secret: Use your `RAZORPAY_WEBHOOK_SECRET` from Step 2.3
   - Save and test

**Status:** ⬜ [Webhook configured]

### Test 5.4: Optional Payment Test
1. Create test order (if admin access set up)
2. Proceed to payment
3. Use Razorpay test card: `4111 1111 1111 1111` / any future expiry
4. Payment should process
5. Order status should update

**Status:** ⬜ [Payment flow works]

---

## 🎉 DEPLOYMENT COMPLETE

When all steps are done, you'll have:

✅ **Backend** (pos-backend): Docker container, auto-scaling, always-on (after 15 min inactivity sleeps for free tier)  
✅ **Frontend** (pos-frontend): Static SPA, always-on, instant loads  
✅ **Database** (MySQL): External, your data secure  
✅ **Payments** (Razorpay): Live, webhook configured  
✅ **Email** (Gmail): Configured for notifications  

---

## 📞 TROUBLESHOOTING

### Backend not starting?
- Check logs in Render dashboard: "Logs" tab
- Verify all 20 env vars are set
- Verify MySQL connection (DB_HOST, DB_PORT, credentials)

### Frontend build failing?
- Check Render logs
- Verify `VITE_API_BASE_URL` is set correctly
- Run locally: `cd pos-frontend-vite && npm run build` to test

### CORS errors?
- Verify `CORS_ALLOWED_ORIGINS` matches frontend URL exactly
- Restart backend after updating env vars

### Payments not working?
- Verify Razorpay keys are correct
- Check webhook is configured in Razorpay dashboard
- Use test keys (rzp_test_*)

---

## 🚀 LIVE URLS (After deployment)

**Frontend:** https://pos-frontend-abc123.onrender.com  
**Backend:** https://pos-backend-abc123.onrender.com  
**GitHub:** https://github.com/nehaj-24/-pos-system

---

**Next:** Start with Phase 1 (Database) and work through each phase. Reply when ready to begin or if you hit any issues.
