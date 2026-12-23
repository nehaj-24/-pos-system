# Action Items - Priority Implementation Checklist

## 🔴 CRITICAL (Do Immediately - Today)

### [ ] 1. Secure Your API Keys
**Time**: 15 minutes

1. Log into Razorpay Dashboard (razorpay.com)
   - Go to Settings → API Keys
   - Delete or regenerate existing test keys
   - Note new API key and secret

2. Log into Google Cloud Console
   - Find Gemini API credentials
   - Delete or regenerate API key
   - Note new API key

3. Change Database Password
   - Connect to MySQL as root
   - Run: `ALTER USER 'root'@'localhost' IDENTIFIED BY 'new-secure-password';`
   - Save new password securely

**Done?** ☐ Razorpay keys rotated ☐ Gemini key rotated ☐ DB password changed

---

### [ ] 2. Remove .env from Git History
**Time**: 10 minutes

Your `.env` file is in git and contains the exposed keys. Remove it:

**Option A: Using git filter-branch**
```bash
cd "your-project-path"
git filter-branch --tree-filter 'rm -f pos-backend/.env' HEAD
git push --force origin main  # WARNING: Force push, coordinate with team
```

**Option B: Using BFG Repo-Cleaner (Easier)**
```bash
# Install BFG (npm install -g bfg)
bfg --delete-files pos-backend/.env
git reflog expire --expire=now --all
git gc --prune=now
git push --force origin main
```

**Warning**: Force push will rewrite history. Coordinate with team if shared repo.

**Done?** ☐ Removed from git history ☐ Verified not in commits

---

### [ ] 3. Generate New JWT Secret
**Time**: 5 minutes

Generate a cryptographically secure 256-bit secret:

**On macOS/Linux:**
```bash
openssl rand -base64 32
# Example output: X7jKmP2qRvWzN9aBcDeFgHiJkLmNoPqRsTuVwXyZ1a2=
```

**On Windows PowerShell:**
```powershell
[Convert]::ToBase64String([System.Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
# Example output: vK3mN2pQrStUvWxYzAbCdEfGhIjKlMnOpQrStUvWxY=
```

**On Windows Command Prompt:**
```cmd
certutil -f -encodehex -v null | findstr /r "^[0-9a-f]" | head -c 64
```

Save this secret securely (password manager, .env, etc.)

**Done?** ☐ Secret generated ☐ Saved securely

---

### [ ] 4. Create Local .env File
**Time**: 5 minutes

```bash
# Create pos-backend/.env with your new keys:

PORT=5000
DB_HOST=localhost
DB_PORT=3306
DB_NAME=nehapos_shops
DB_USERNAME=root
DB_PASSWORD=your-new-password-here

SPRING_PROFILES_ACTIVE=dev
FRONTEND_URL=http://localhost:5173
CORS_ALLOWED_ORIGINS=http://localhost:5173,http://localhost:3000

JWT_SECRET=your-new-256bit-secret-here

RAZORPAY_API_KEY=your-new-api-key-here
RAZORPAY_API_SECRET=your-new-api-secret-here
RAZORPAY_WEBHOOK_SECRET=your-webhook-secret

GEMINI_API_KEY=your-new-gemini-key-here
GEMINI_MODEL=gemini-1.5-flash
```

**Verify**: Check that pos-backend/.env is in .gitignore ✅

**Done?** ☐ Local .env created ☐ All keys replaced ☐ In .gitignore

---

### [ ] 5. Test Backend Startup
**Time**: 10 minutes

```bash
cd pos-backend

# Option 1: Using Maven
mvn clean spring-boot:run

# Option 2: Using Java directly
mvn clean package
java -jar target/pos-system-0.0.1-SNAPSHOT.jar
```

**Expected output**:
```
Started PosSystemApplication in X.XXX seconds
```

**If fails**, check for:
- Missing environment variables (check error message)
- Database connection issues (verify MySQL is running)
- JWT_SECRET not set

**Done?** ☐ Backend starts successfully ☐ No configuration errors

---

## 🟠 HIGH PRIORITY (This Week)

### [ ] 6. Implement JWT Token Refresh Logic
**Time**: 1-2 hours

**Current problem**: Users don't auto-logout when token expires.

**File**: `pos-frontend-vite/src/App.jsx`

**Current code** (line 20-26):
```javascript
useEffect(() => {
  const jwt = localStorage.getItem("jwt");
  if (jwt) {
    dispatch(getUserProfile(jwt));
  }
}, [dispatch]);
```

**Fix**:
1. Create `src/utils/jwtUtils.js`:
```javascript
export function isTokenExpired(token) {
  if (!token) return true;
  
  try {
    const decoded = JSON.parse(atob(token.split('.')[1]));
    const currentTime = Date.now() / 1000;
    return decoded.exp < currentTime;
  } catch (error) {
    return true;
  }
}
```

2. Update `App.jsx`:
```javascript
import { isTokenExpired } from './utils/jwtUtils';

useEffect(() => {
  const jwt = localStorage.getItem("jwt");
  if (jwt) {
    if (isTokenExpired(jwt)) {
      localStorage.removeItem("jwt");
      dispatch(logout());
    } else {
      dispatch(getUserProfile(jwt));
    }
  }
}, [dispatch]);
```

**Test**: 
- Log in
- Wait until token expires (or manually set expiration to 10 seconds in JWT_EXPIRATION_MS)
- Verify auto-logout occurs

**Done?** ☐ Token expiration check implemented ☐ Auto-logout working

---

### [ ] 7. Add Webhook Signature Validation
**Time**: 1-2 hours

**File**: `pos-backend/src/main/java/com/zosh/controller/OrderController.java`

**Current**: No signature validation on Razorpay webhooks

**Add validation**:
```java
import org.springframework.web.bind.annotation.*;
import com.razorpay.Utils;
import com.razorpay.RazorpayException;

@PostMapping("/razorpay-webhook")
public ResponseEntity<?> handleRazorpayWebhook(
    @RequestBody String payload,
    @RequestHeader("X-Razorpay-Signature") String signature) {
    
    try {
        // Verify webhook signature
        boolean isValid = Utils.verifySignature(payload, signature, webhookSecret);
        
        if (!isValid) {
            return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body("Invalid signature");
        }
        
        // Process webhook only if signature is valid
        JSONObject json = new JSONObject(payload);
        // ... handle payment event
        
        return ResponseEntity.ok("Webhook processed");
        
    } catch (RazorpayException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }
}
```

**Test**:
- Trigger test webhook from Razorpay dashboard
- Verify signature validation passes
- Send tampered payload and verify rejection

**Done?** ☐ Webhook signature validation added ☐ Tested with Razorpay

---

### [ ] 8. Fix Frontend Linting Errors
**Time**: 2-3 hours

See `FRONTEND_FIXES.md` for detailed examples.

Quick fix:
```bash
cd pos-frontend-vite
npm run lint -- --fix
```

Then manually fix any remaining issues (see FRONTEND_FIXES.md for details).

**Verify**:
```bash
npm run lint
# Should show: 0 errors, 0 warnings
```

**Done?** ☐ ESLint errors fixed ☐ Build passes linting

---

## 🟡 MEDIUM PRIORITY (This Month)

### [ ] 9. Optimize Frontend Bundle Size
**Time**: 2-3 hours

Currently 2.8MB, should be under 1MB.

**In `pos-frontend-vite/vite.config.js`**, add code-splitting:
```javascript
export default {
  // ... existing config
  build: {
    rollupOptions: {
      output: {
        manualChunks: {
          'vendor': ['react', 'react-dom', 'react-redux'],
          'ui': ['@radix-ui/react-*', 'tailwindcss'],
          'charts': ['recharts'],
          'forms': ['react-hook-form', 'formik']
        }
      }
    }
  }
}
```

**Also implement lazy loading** for routes in `App.jsx`:
```javascript
import { lazy, Suspense } from 'react';

const SuperAdminRoutes = lazy(() => import('./routes/SuperAdminRoutes'));
const StoreRoutes = lazy(() => import('./routes/StoreRoutes'));

// In render:
<Suspense fallback={<Loading />}>
  <SuperAdminRoutes />
</Suspense>
```

**Verify**:
```bash
npm run build
# Check dist/assets/ - chunks should be < 500KB each
```

**Done?** ☐ Code-splitting configured ☐ Lazy loading added ☐ Bundle optimized

---

### [ ] 10. Add Environment Variable Validation
**Time**: 1 hour

**File**: `pos-backend/src/main/java/com/zosh/configrations/AppConfig.java`

Add validation at startup:
```java
import org.springframework.context.annotation.Configuration;
import jakarta.annotation.PostConstruct;

@Configuration
public class EnvironmentValidator {
    
    @PostConstruct
    public void validateRequiredEnvironmentVariables() {
        String[] requiredVars = {
            "JWT_SECRET",
            "DB_PASSWORD",
            "RAZORPAY_API_KEY",
            "RAZORPAY_API_SECRET"
        };
        
        for (String var : requiredVars) {
            String value = System.getenv(var);
            if (value == null || value.isBlank()) {
                throw new IllegalStateException(
                    "Required environment variable not set: " + var
                );
            }
        }
    }
}
```

**Test**:
```bash
# Try running without JWT_SECRET
java -jar target/pos-system.jar
# Should fail with clear error message
```

**Done?** ☐ Validation implemented ☐ Clear error messages

---

### [ ] 11. Update Node.js Version
**Time**: 30 minutes

Currently 18.20.4, recommended 20.19+.

```bash
# Using nvm (Node Version Manager)
nvm install 20.19.0
nvm use 20.19.0
nvm alias default 20.19.0

# Or download from nodejs.org
# Download and install latest LTS
```

**Verify**:
```bash
node --version  # Should be v20.19.0+
```

**Done?** ☐ Node.js upgraded to 20.19+

---

### [ ] 12. Document Environment Setup
**Time**: 1 hour

Create `ENVIRONMENT_SETUP.md`:
```markdown
# Environment Setup Guide

## Development Setup

### Prerequisites
- Node.js 20.19+
- Java 17
- Maven 3.8+
- MySQL 5.7+

### Step 1: Backend .env
Create pos-backend/.env with:
[list all variables]

### Step 2: Start MySQL
[commands]

### Step 3: Start Backend
mvn spring-boot:run

### Step 4: Start Frontend
npm install
npm run dev

### Step 5: Access Application
http://localhost:5173
```

**Done?** ☐ Setup documentation created ☐ Shared with team

---

## 📋 Tracking Checklist

Print this checklist and mark off completed items:

### CRITICAL (Deadline: Today)
- [ ] 1. Secure API keys
- [ ] 2. Remove .env from git
- [ ] 3. Generate JWT secret
- [ ] 4. Create local .env
- [ ] 5. Test backend startup

**Progress**: 0/5 ☐

### HIGH PRIORITY (Deadline: End of Week)
- [ ] 6. JWT refresh logic
- [ ] 7. Webhook validation
- [ ] 8. Fix linting errors

**Progress**: 0/3 ☐

### MEDIUM PRIORITY (Deadline: End of Month)
- [ ] 9. Bundle optimization
- [ ] 10. Env validation
- [ ] 11. Node.js upgrade
- [ ] 12. Documentation

**Progress**: 0/4 ☐

### Overall Progress
Completed: 0/12 (0%)

---

## If You Need Help

1. **Backend won't start**: Check FIXES_APPLIED.md → "Environment Variables You Need to Set"
2. **Frontend linting errors**: See FRONTEND_FIXES.md for specific examples
3. **Webhook issues**: Refer to Razorpay documentation + PROJECT_AUDIT.md
4. **Environment setup**: See QUICK_SUMMARY.txt → "ENVIRONMENT VARIABLES REFERENCE"

---

## Additional Resources

- Razorpay API Docs: https://razorpay.com/docs/
- Google Gemini API: https://ai.google.dev/
- Spring Boot Security: https://spring.io/guides/gs/securing-web/
- React Best Practices: https://react.dev/

---

**Last Updated**: 2026-12-23
**Status**: Ready for implementation
