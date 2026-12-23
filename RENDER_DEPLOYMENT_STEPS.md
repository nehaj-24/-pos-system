# 🚀 Render Deployment - Step by Step

**Status:** Ready to Deploy  
**Repository:** https://github.com/prashanthrao-19/prash-pos.git  
**Current Branch:** main

---

## ✅ Pre-Deployment Verification

### Local Builds Complete
```
✅ Backend JAR: pos-system-0.0.1-SNAPSHOT.jar (75.06 MB)
✅ Frontend Build: dist/ (3.22 MB)
✅ Git Repository: Initialized and connected to GitHub
✅ Credentials: Received (Razorpay, Gemini, Gmail)
```

### Credentials to Configure in Render
```
RAZORPAY_API_KEY = rzp_test_TixyEprSNfs4Y9
RAZORPAY_API_SECRET = XE3W9O2luow7ubc22uueUHRD
RAZORPAY_WEBHOOK_SECRET = [will generate in Render]

GEMINI_API_KEY = AQ.AbRNRLJNTNAP-9qeQ8Pyb6-1RCPNqWux9h7lHDufflTIqNnlKQ

MAIL_USERNAME = prashanthrao115@gmail.com
MAIL_PASSWORD = chinnushwetha725991

DATABASE = Render MySQL (auto-provisioned)
```

---

## 📋 Deployment Steps

### STEP 1: Create Render Account & Connect GitHub

**What to do:**
1. Go to https://render.com
2. Click "Sign Up"
3. Choose "Sign up with GitHub"
4. Authorize Render to access your GitHub

**GitHub Account:** prashanthrao-19  
**Repository:** prash-pos

**Expected:** Render connects to your GitHub and shows your repositories

---

### STEP 2: Create Backend Service (Java)

**In Render Dashboard:**

1. Click "New +" → "Web Service"
2. Select Repository: `prash-pos`
3. Fill in Details:
   ```
   Name: pos-backend
   Environment: Java
   Build Command: mvn clean package -DskipTests
   Start Command: java -jar target/pos-system-0.0.1-SNAPSHOT.jar
   ```

4. Click "Advanced" and add Environment Variables:
   ```
   PORT = 5000
   SPRING_PROFILES_ACTIVE = prod
   
   DB_HOST = [will get from MySQL service]
   DB_PORT = 3306
   DB_NAME = nehapos_shops
   DB_USERNAME = admin
   DB_PASSWORD = [will generate during MySQL setup]
   
   JWT_SECRET = [generate: at least 32 random characters]
   
   FRONTEND_URL = [will update after frontend deploys]
   CORS_ALLOWED_ORIGINS = [will update after frontend deploys]
   
   RAZORPAY_API_KEY = rzp_test_TixyEprSNfs4Y9
   RAZORPAY_API_SECRET = XE3W9O2luow7ubc22uueUHRD
   RAZORPAY_WEBHOOK_SECRET = whsec_test_[your_webhook_secret]
   
   GEMINI_API_KEY = AQ.AbRNRLJNTNAP-9qeQ8Pyb6-1RCPNqWux9h7lHDufflTIqNnlKQ
   GEMINI_MODEL = gemini-1.5-flash
   
   MAIL_HOST = smtp.gmail.com
   MAIL_PORT = 587
   MAIL_USERNAME = prashanthrao115@gmail.com
   MAIL_PASSWORD = chinnushwetha725991
   ```

5. Click "Create Web Service"
6. **Wait:** Render starts building (takes ~2-3 minutes)

---

### STEP 3: Create MySQL Database Service

**In Render Dashboard:**

1. Click "New +" → "MySQL"
2. Fill in Details:
   ```
   Name: pos-mysql
   Database: nehapos_shops
   User: admin
   ```
3. Click "Create Database"
4. **Wait:** MySQL service spins up

**After MySQL Created:**
- Copy the connection string shown
- Extract: `DB_HOST`, `DB_PORT`, `DB_USERNAME`, `DB_PASSWORD`
- Update Backend service environment variables with these values

---

### STEP 4: Create Frontend Service (Static)

**In Render Dashboard:**

1. Click "New +" → "Static Site"
2. Select Repository: `prash-pos`
3. Fill in Details:
   ```
   Name: pos-frontend
   Build Command: cd pos-frontend-vite && npm install && npm run build
   Publish Directory: pos-frontend-vite/dist
   ```

4. Click "Create Static Site"
5. **Wait:** Frontend builds (takes ~1-2 minutes)

**After Frontend Deployed:**
- Copy the public URL (e.g., https://pos-frontend-abc123.onrender.com)
- Update Backend `FRONTEND_URL` and `CORS_ALLOWED_ORIGINS` with this URL
- Backend will auto-redeploy

---

### STEP 5: Configure Database Connection

**After MySQL service is ready:**

1. Go to MySQL service details
2. Find "Connections" section
3. Copy the "Internal Database URL"
4. Example format:
   ```
   mysql://admin:password@pos-mysql.render.internal:3306/nehapos_shops
   ```

5. Extract values:
   - `DB_HOST` = pos-mysql.render.internal
   - `DB_PORT` = 3306
   - `DB_NAME` = nehapos_shops
   - `DB_USERNAME` = admin
   - `DB_PASSWORD` = [from connection string]

6. Update Backend environment variables
7. Backend will auto-redeploy and create schema

---

### STEP 6: Update Environment Variables

**Backend Service Updates:**

After Frontend URL is known:
1. Go to Backend service
2. Click "Environment"
3. Update:
   ```
   FRONTEND_URL = https://pos-frontend-abc123.onrender.com
   CORS_ALLOWED_ORIGINS = https://pos-frontend-abc123.onrender.com
   ```
4. Save → Backend auto-redeploys

---

### STEP 7: Verify All Services Running

**In Render Dashboard:**

Check status of all three services:
```
✅ pos-backend (Java Web Service)
   Status: Live / Running
   URL: https://pos-backend-abc123.onrender.com
   
✅ pos-frontend (Static Site)
   Status: Live
   URL: https://pos-frontend-abc123.onrender.com
   
✅ pos-mysql (MySQL Database)
   Status: Available
   Internal URL: pos-mysql.render.internal:3306
```

---

## 🧪 Testing After Deployment

### Test 1: Backend API
```
GET https://pos-backend-abc123.onrender.com/api/health
Expected: JSON response or OK
```

### Test 2: Frontend Load
```
Open https://pos-frontend-abc123.onrender.com
Expected: POS login page loads
```

### Test 3: Login
```
Try to login with any credentials
Expected: Either login success or proper error
(database will be empty initially)
```

### Test 4: Check Logs
```
Backend Service → Logs
Look for:
  ✅ "Started PosSystemApplication" - App running
  ✅ "Database connected" - DB connection OK
  ⚠️ No major errors
```

---

## 🔧 If Something Fails

### Backend Won't Start
**Check:**
1. Backend Service → Logs
2. Look for error message
3. Common issues:
   - Database credentials wrong → Update in Environment
   - Database not ready → Wait 1-2 min, redeploy
   - JAR not building → Check build logs, verify pom.xml

**To Redeploy:**
1. Backend Service → Redeploy
2. Or make a commit to GitHub and push

### Frontend Not Loading
**Check:**
1. Frontend Service → Logs
2. Build output visible there
3. Common issues:
   - npm modules fail → Clear cache, redeploy
   - Build command wrong → Verify exact path

**To Redeploy:**
1. Frontend Service → Clear build cache → Redeploy

### Database Connection Failed
**Check:**
1. Backend Environment variables are correct
2. Backend can reach `pos-mysql.render.internal:3306`
3. Database password matches

**To Fix:**
1. Go to pos-mysql → Connections
2. Copy correct credentials
3. Update Backend environment
4. Backend will auto-reconnect

---

## 📊 Expected Outcomes

### Free Tier Behavior
```
Backend: Sleeps after 15 minutes of inactivity
  → First request: ~30 seconds
  → Subsequent requests: Normal speed
  
Frontend: Always available (no sleep)
  → Loads instantly

Database: Always available
  → No sleep
```

### After Deployment Complete
```
✅ Live frontend: pos-frontend-abc123.onrender.com
✅ Live backend API: pos-backend-abc123.onrender.com
✅ Database: Connected and ready
✅ All credentials configured
✅ Ready for testing
```

---

## 🚀 Final Verification Checklist

Before considering deployment complete:

- [ ] Backend service shows "Live" status
- [ ] Frontend service shows "Live" status
- [ ] MySQL service shows "Available" status
- [ ] Frontend URL loads login page
- [ ] Backend API responds to requests
- [ ] Database credentials in Backend environment
- [ ] All 15 environment variables set
- [ ] No major errors in service logs
- [ ] Frontend can reach backend API (check Network tab)

---

## 📝 Configuration Summary

| Service | Type | URL | Status |
|---------|------|-----|--------|
| Backend | Java Spring Boot | https://pos-backend-*.onrender.com | Running |
| Frontend | React SPA | https://pos-frontend-*.onrender.com | Running |
| Database | MySQL | pos-mysql.render.internal:3306 | Available |

---

## 🎯 Next Steps After Deployment

1. **Test Login:**
   - Create test user in database
   - Test login functionality

2. **Configure Webhooks:**
   - Razorpay dashboard → Webhooks
   - Add: https://pos-backend-*.onrender.com/api/payments/razorpay/webhook

3. **Test Features:**
   - Create order
   - Check loyalty points
   - View sales trends
   - Test payments

4. **Monitor:**
   - Check logs regularly
   - Monitor performance
   - Look for errors

5. **Updates:**
   - Make code changes locally
   - Commit and push to GitHub
   - Render auto-redeploys

---

**DEPLOYMENT GUIDE COMPLETE** ✅

**Ready to follow these steps?** Tell me when you're ready to start, or if you need clarification on any step.
