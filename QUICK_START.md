# Quick Start - Run POS System

Your project is clean and ready to run. Here's how to start developing.

## ✅ What's Built & Ready

✅ Backend compiled (pos-system-0.0.1-SNAPSHOT.jar)
✅ Frontend compiled (dist/ folder)
✅ All dependencies installed
✅ No deployment files cluttering the repo

## 🚀 Start Backend

```bash
cd pos-backend
./mvnw spring-boot:run
```

**Expected output:**
```
Application started successfully
Listening on http://localhost:5000
```

**Note:** Backend uses dev config (`application-dev.yml`) with:
- Database: `nehapos_shops` on localhost
- Default user: root / prashanth
- Features enabled: Razorpay, Gemini, Gmail

## 🎨 Start Frontend

In a new terminal:

```bash
cd pos-frontend-vite
npm run dev
```

**Expected output:**
```
Local:   http://localhost:5173/
Press q to quit
```

Frontend will auto-open in browser.

## 🧪 Test the System

1. **Frontend loads?** → Go to http://localhost:5173
2. **Backend responds?** → Frontend will make API calls automatically
3. **Console clean?** → Check F12 → Console tab for errors

## 🔧 Configuration

### Backend - Database
If you want to use your own MySQL:

Edit `pos-backend/src/main/resources/application-dev.yml`:
```yaml
datasource:
  url: jdbc:mysql://[HOST]:3306/[DBNAME]
  username: [USER]
  password: [PASSWORD]
```

### Frontend - API URL
Edit `pos-frontend-vite/.env.development`:
```
VITE_API_BASE_URL=http://localhost:5000
```

## 📦 Build for Production

**Backend:**
```bash
cd pos-backend
./mvnw clean package
# Creates: target/pos-system-0.0.1-SNAPSHOT.jar
```

**Frontend:**
```bash
cd pos-frontend-vite
npm run build
# Creates: dist/ folder with static files
```

## 🐳 Docker (Optional)

Backend has a Dockerfile ready:
```bash
cd pos-backend
docker build -t pos-backend .
docker run -p 5000:5000 -e SPRING_PROFILES_ACTIVE=prod pos-backend
```

## 📁 What's in the Project

```
pos-source-code/
├── pos-backend/              # Spring Boot app
│   ├── src/main/java/        # 186 Java classes
│   ├── src/main/resources/   # Config files
│   ├── pom.xml              # Maven dependencies
│   └── Dockerfile           # Docker setup
├── pos-frontend-vite/        # React app
│   ├── src/                 # React components
│   ├── package.json         # NPM dependencies
│   └── vite.config.js       # Vite config
└── README.md                # Project info
```

## ✅ Verification Checklist

After starting both frontend and backend:

- [ ] Frontend loads without errors (http://localhost:5173)
- [ ] Backend is running (http://localhost:5000/api/health or any endpoint)
- [ ] Browser console has no CORS errors
- [ ] Can log in (if database is set up)
- [ ] Payments work with Razorpay test keys
- [ ] Email notifications send (if Gmail is configured)

## 🆘 Troubleshooting

**Backend won't start?**
- Check MySQL is running
- Verify database `nehapos_shops` exists
- Check port 5000 is not in use

**Frontend shows blank page?**
- Check browser console (F12)
- Verify VITE_API_BASE_URL is correct
- Clear cache and hard refresh (Ctrl+Shift+R)

**CORS errors?**
- Ensure backend is running on port 5000
- Check application-dev.yml CORS config
- Restart backend if you changed CORS settings

## 📞 Project is Ready!

Backend: Java 17 + Spring Boot 3.5.3
Frontend: React 19 + Vite
Database: MySQL (Razorpay, Gemini, Gmail integrated)

Start coding! 🎉
