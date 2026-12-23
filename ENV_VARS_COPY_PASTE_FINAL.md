# ✅ 20 ENV VARS - COPY & PASTE TO RENDER

**Use this sheet to add variables to Render Web Service.**

---

## 🎯 WHERE TO PASTE

1. Go to Render: https://render.com/dashboard
2. Click: Web Service → pos-backend
3. Click: Environment (tab on left)
4. Click: "Add Environment Variable"
5. For each row below:
   - Left field (green): KEY
   - Right field: VALUE
   - Click "+" to add next
6. Click "Save" when all 20 done

---

## 📋 20 VARIABLES

### GROUP 1: DATABASE (5 variables)

| # | KEY | VALUE |
|---|-----|-------|
| 1 | `DB_HOST` | `[YOUR_MYSQL_HOST]` ⚠️ You provide |
| 2 | `DB_PORT` | `3306` |
| 3 | `DB_NAME` | `nehapos_shops` |
| 4 | `DB_USERNAME` | `[YOUR_MYSQL_USER]` ⚠️ You provide |
| 5 | `DB_PASSWORD` | `[YOUR_MYSQL_PASSWORD]` ⚠️ You provide |

---

### GROUP 2: SERVER (2 variables)

| # | KEY | VALUE |
|---|-----|-------|
| 6 | `PORT` | `5000` |
| 7 | `SPRING_PROFILES_ACTIVE` | `prod` |

---

### GROUP 3: JWT (2 variables)

| # | KEY | VALUE |
|---|-----|-------|
| 8 | `JWT_SECRET` | `7f8a9c2e1d4b6f3a9e2c5d8a1b4c7f0e9d2a5c8b1e4f7a0d3c6f9a2e5b8c1d4f` |
| 9 | `JWT_EXPIRATION_MS` | `86400000` |

---

### GROUP 4: FRONTEND URLs (3 variables)

| # | KEY | VALUE |
|---|-----|-------|
| 10 | `FRONTEND_URL` | `https://pos-frontend-abc123.onrender.com` ⏸️ Update in Phase 4 |
| 11 | `FRONTEND_RESET_URL` | `https://pos-frontend-abc123.onrender.com/auth/reset-password?token=` ⏸️ Update in Phase 4 |
| 12 | `CORS_ALLOWED_ORIGINS` | `https://pos-frontend-abc123.onrender.com` ⏸️ Update in Phase 4 |

---

### GROUP 5: RAZORPAY (3 variables)

| # | KEY | VALUE |
|---|-----|-------|
| 13 | `RAZORPAY_API_KEY` | `rzp_test_TixyEprSNfs4Y9` |
| 14 | `RAZORPAY_API_SECRET` | `XE3W9O2luow7ubc22uueUHRD` |
| 15 | `RAZORPAY_WEBHOOK_SECRET` | `9e3c5a7f1b4d8e2a6c9f0d3e7a1c5b8f2e4a9c6d1f3b7a0e2d5c8f1a4e7b0d9c` |

---

### GROUP 6: GEMINI (2 variables)

| # | KEY | VALUE |
|---|-----|-------|
| 16 | `GEMINI_API_KEY` | `AQ.AbRNRLJNTNAP-9qeQ8Pyb6-1RCPNqWux9h7lHDufflTIqNnlKQ` |
| 17 | `GEMINI_MODEL` | `gemini-1.5-flash` |

---

### GROUP 7: EMAIL (3 variables)

| # | KEY | VALUE |
|---|-----|-------|
| 18 | `MAIL_HOST` | `smtp.gmail.com` |
| 19 | `MAIL_PORT` | `587` |
| 20 | `MAIL_USERNAME` | `prashanthrao115@gmail.com` |
| + | `MAIL_PASSWORD` | `[YOUR_GMAIL_APP_PASSWORD]` ⚠️ You provide |

---

## ⚠️ YOU NEED TO PROVIDE

Before pasting, get these values:

### 1. Database Credentials
- `DB_HOST`: Your MySQL host (e.g., from PlanetScale, AWS RDS)
- `DB_USERNAME`: Your MySQL username
- `DB_PASSWORD`: Your MySQL password

**Get these from:**
- PlanetScale: Dashboard → Database → Connections
- AWS RDS: RDS Dashboard → Databases → Your DB → Endpoint

### 2. Gmail App Password
- `MAIL_PASSWORD`: 16-character app password (NOT your regular Gmail password)

**Get this from:**
1. https://myaccount.google.com/security
2. Find: "App passwords" (requires 2FA)
3. Create: Password for Mail + Windows Computer
4. Copy: 16-character password (looks like `xxxx xxxx xxxx xxxx`)

---

## 🚀 QUICK REFERENCE

**Total variables:** 20
- ✅ Ready to copy: 15 variables
- ⚠️ You provide: 3 variables (DB credentials)
- ⚠️ You provide: 1 variable (Gmail app password)
- ⏸️ Update later: 3 variables (frontend URLs in Phase 4)

---

## 📝 COPY-PASTE BLOCKS

### COPY & PASTE NOW (15 variables ready)

If you've already filled in DB_HOST, DB_USERNAME, DB_PASSWORD, MAIL_PASSWORD:

**All at once:**
```
PORT = 5000
SPRING_PROFILES_ACTIVE = prod
DB_HOST = [YOUR_VALUE]
DB_PORT = 3306
DB_NAME = nehapos_shops
DB_USERNAME = [YOUR_VALUE]
DB_PASSWORD = [YOUR_VALUE]
JWT_SECRET = 7f8a9c2e1d4b6f3a9e2c5d8a1b4c7f0e9d2a5c8b1e4f7a0d3c6f9a2e5b8c1d4f
JWT_EXPIRATION_MS = 86400000
FRONTEND_URL = https://pos-frontend-abc123.onrender.com
FRONTEND_RESET_URL = https://pos-frontend-abc123.onrender.com/auth/reset-password?token=
CORS_ALLOWED_ORIGINS = https://pos-frontend-abc123.onrender.com
RAZORPAY_API_KEY = rzp_test_TixyEprSNfs4Y9
RAZORPAY_API_SECRET = XE3W9O2luow7ubc22uueUHRD
RAZORPAY_WEBHOOK_SECRET = 9e3c5a7f1b4d8e2a6c9f0d3e7a1c5b8f2e4a9c6d1f3b7a0e2d5c8f1a4e7b0d9c
GEMINI_API_KEY = AQ.AbRNRLJNTNAP-9qeQ8Pyb6-1RCPNqWux9h7lHDufflTIqNnlKQ
GEMINI_MODEL = gemini-1.5-flash
MAIL_HOST = smtp.gmail.com
MAIL_PORT = 587
MAIL_USERNAME = prashanthrao115@gmail.com
MAIL_PASSWORD = [YOUR_VALUE]
```

---

## ❓ FAQ

**Q: Where do I get DB_HOST?**
A: From your MySQL provider (PlanetScale connection string, AWS RDS endpoint, or your server IP)

**Q: What's JWT_SECRET for?**
A: Encrypts login tokens. It's a pre-generated secure random string.

**Q: Why update frontend URLs later?**
A: Because you get the frontend URL after deploying to Render (Phase 3). Then update these 3 in Phase 4.

**Q: Which variables are most important?**
A: DATABASE and MAIL_PASSWORD - if these are wrong, the app won't start or send emails.

---

## ✅ CHECKLIST

Before adding to Render:
- [ ] MySQL database created (`nehapos_shops`)
- [ ] `schema.sql` imported into database
- [ ] Have DB_HOST, DB_USERNAME, DB_PASSWORD
- [ ] Have Gmail app password (16 chars)
- [ ] Render Web Service created
- [ ] Ready to add 20 variables

---

**All set?** Go to Render, add these 20 variables, hit Save, and the backend deploys automatically!

Questions? See RENDER_DEPLOY_NOW.md in your GitHub repo.
