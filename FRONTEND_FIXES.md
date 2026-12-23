# Frontend Linting Fixes Guide

Your frontend has 25+ ESLint errors, mostly unused variables and React hooks issues. Here's how to fix them systematically.

## Error Categories & Fixes

### 1. Unused Function Parameters (8 issues)

**Issue**: Redux thunk handlers don't use their `action` parameter

**Location**: `src/Redux Toolkit/features/auth/authSlice.js` (Lines 76, 98)

**Before**:
```javascript
.addCase(loginUser.fulfilled, (state, action) => {
  // action is never used
  state.user = null;
  state.jwt = null;
})
```

**After**:
```javascript
.addCase(loginUser.fulfilled, (state) => {  // Remove unused action
  state.user = null;
  state.jwt = null;
})
```

**Files to check**:
- `src/Redux Toolkit/features/auth/authSlice.js` (lines 76, 98)
- `src/components/chatbot/ChatBot.jsx` (lines 197, 223, 247)
- `src/pages/SuperAdminDashboard/store/StoreTable.jsx` (line 51)

---

### 2. Unused Variables (12+ issues)

**Issue**: Variables declared but never used in component logic

**Example 1**: `src/components/chatbot/ChatBot.jsx` (line 87)

**Before**:
```javascript
const [remaining, setRemaining] = useState(0);  // ← declared but never used

export default ChatBot;
```

**After**:
```javascript
// Remove entire line if not needed, or comment with reason
// const [remaining, setRemaining] = useState(0);  // TODO: Implement in v2
```

**Example 2**: `src/pages/Branch Manager/Customers/Customers.jsx` (line 32)

**Before**:
```javascript
const initialCustomers = [
  // ... customer data
];  // ← Never used

const [customers, setCustomers] = useState([]);  // Using default instead
```

**After**:
```javascript
// If initialCustomers is truly not needed, remove it
// Or use it properly:
const [customers, setCustomers] = useState(initialCustomers);
```

**Files to check**:
- `src/components/chatbot/ChatBot.jsx` (line 87, 213)
- `src/pages/Branch Manager/Customers/Customers.jsx` (lines 32, 137, 149)
- `src/pages/Branch Manager/Employees/BranchEmployees.jsx` (lines 36, 52, 112)
- `src/pages/SuperAdminDashboard/ExportsPage.jsx` (line 101)
- `src/pages/SuperAdminDashboard/SuperAdminDashboard.jsx` (line 8)
- `src/pages/cashier/Sidebar/CashierSideBar.jsx` (lines 15, 15)

---

### 3. React Hook Dependencies (3 issues)

**Issue**: useEffect missing dependencies in dependency array

**Location**: `src/pages/Branch Manager/Refunds/Refunds.jsx` (line 28)

**Before**:
```javascript
useEffect(() => {
  dispatch(getAllRefunds());  // ← dispatch is used but not in dependencies
}, []);  // ← Empty array is wrong
```

**After**:
```javascript
useEffect(() => {
  dispatch(getAllRefunds());
}, [dispatch]);  // ← Add dispatch to dependencies
```

**Files to check**:
- `src/pages/Branch Manager/Refunds/Refunds.jsx` (line 28)
- `src/pages/Branch Manager/Transaction/Transactions.jsx` (line 44)
- `src/pages/cashier/customer/CustomerLookupPage.jsx` (line 120)

---

### 4. Unused Imports (8 issues)

**Issue**: Import something but never use it

**Location**: `src/pages/SuperAdminDashboard/subscription/EditPlanDialog.jsx` (line 1)

**Before**:
```javascript
import { useEffect } from 'react';  // ← Imported but not used

export default EditPlanDialog;
```

**After**:
```javascript
// Remove unused import

export default EditPlanDialog;
```

**Files to check**:
- `src/pages/SuperAdminDashboard/subscription/EditPlanDialog.jsx` (useEffect)
- `src/pages/Branch Manager/Employees/EmployeeDialogs.jsx` (branchAdminRole)
- `src/pages/Branch Manager/Refunds/Refunds.jsx` (getAllRefunds)
- `src/pages/cashier/order/OrderDetails/OrderInformation.jsx` (getStatusBadgeVariant)
- `src/pages/cashier/order/OrderTable.jsx` (getPaymentModeLabel)
- `src/pages/cashier/ShiftSummary/components/PaymentSummaryCard.jsx` (getPaymentMethodLabel)
- `src/pages/cashier/ShiftSummary/components/RecentOrdersCard.jsx` (getPaymentMethodLabel)

---

### 5. React Component Separation (10 issues)

**Issue**: Component files export non-component code (React fast refresh limitation)

**Location**: `src/components/ui/badge.jsx` (line 44)

**Before**:
```javascript
// ❌ This breaks fast refresh
export const badgeVariants = cva(...);  // ← Function export

export function Badge() {
  return <div>...</div>;
}
```

**After**:
```javascript
// ✅ Create separate constants file
// File: src/components/ui/badge.constants.js
export const badgeVariants = cva(...);

// File: src/components/ui/badge.jsx
import { badgeVariants } from './badge.constants';

export function Badge() {
  return <div>...</div>;
}
```

**Files to split**:
- `src/components/ui/badge.jsx` - Create `badge.constants.js`
- `src/components/ui/button.jsx` - Create `button.constants.js`
- `src/components/ui/form.jsx` - Create `form.constants.js`
- `src/components/ui/navigation-menu.jsx` - Create `navigation-menu.constants.js`
- `src/components/ui/sidebar.jsx` - Create `sidebar.constants.js`
- `src/components/ui/toggle.jsx` - Create `toggle.constants.js`
- `src/components/ui/use-toast.jsx` - Create `use-toast.utils.js`

---

### 6. Regex Escaping Issues (1 issue)

**Issue**: Unnecessary escape characters in regex

**Location**: `src/pages/cashier/customer/CustomerForm.jsx` (line 33)

**Before**:
```javascript
const phonePattern = /\+/;  // ❌ + doesn't need escaping outside character class
```

**After**:
```javascript
const phonePattern = /\+/;  // ✅ Or use:
const phonePattern = /[+]/;  // ✅ Or if checking for literal plus
```

---

### 7. Constant Conditions (1 issue)

**Issue**: Infinite loop or unreachable code

**Location**: `src/pages/cashier/ShiftSummary/ShiftSummaryPage.jsx` (line 42)

**Before**:
```javascript
while (true) {  // ❌ This creates an infinite loop
  // ... code
}
```

**After**:
```javascript
// Should be:
while (someCondition) {  // ✅ Replace 'true' with actual condition
  // ... code
  if (someEndCondition) break;
}

// Or use for loop:
for (let i = 0; i < items.length; i++) {
  // ... code
}
```

---

## Quick Fix Checklist

### Priority 1 (Do First - Prevents Crashes)
- [ ] Fix React Hook dependencies (3 files)
- [ ] Add missing imports
- [ ] Remove infinite loops/constant conditions

### Priority 2 (Code Quality)
- [ ] Remove unused variables
- [ ] Remove unused function parameters
- [ ] Remove unused imports

### Priority 3 (Best Practices)
- [ ] Split UI component files (10 files)
- [ ] Fix regex escaping

---

## Automated Fixes

### Run ESLint with --fix
Most issues can be fixed automatically:

```bash
cd pos-frontend-vite
npm run lint -- --fix
```

This will automatically fix:
- Unused variables ✅
- Import ordering
- Formatting issues

---

## Manual Review After Automatic Fixes

After running `npm run lint -- --fix`, manually review:

1. **Removed code**: Make sure the right things were deleted
2. **React Hook dependencies**: Verify they're correctly identified
3. **UI file splitting**: Check that the split files import correctly
4. **Logic changes**: Ensure nothing broke in unused parameter removal

---

## Full Example: Fixing ChatBot.jsx

This file has multiple issues. Here's how to fix it completely:

**Current issues in this file**:
- Line 87: `remaining` unused variable
- Line 197: `e` unused exception parameter
- Line 213: `errorMessage` unused variable
- Line 223: `e` unused exception parameter
- Line 247: `err` unused exception parameter

**Step-by-step fix**:

```javascript
// Before (line 87):
const [remaining, setRemaining] = useState(0);

// After:
// Remove if not needed, or:
// const [remaining, setRemaining] = useState(0);  // TODO: v2 feature

// Before (lines 197-198):
const handleSendMessage = async (message) => {
  try {
    // ...
  } catch (e) {  // ← unused
    console.error("Send failed");
  }
};

// After:
const handleSendMessage = async (message) => {
  try {
    // ...
  } catch (error) {  // ← renamed for clarity
    console.error("Send failed:", error);
  }
};

// Apply similar pattern to other catch blocks
```

---

## Post-Fix Verification

After fixing linting errors:

```bash
# Verify no errors remain:
npm run lint

# Should show: "0 errors, 0 warnings"
```

Then rebuild:
```bash
npm run build
```

---

## Recommended Reading

- [ESLint Rules](https://eslint.org/docs/latest/rules/)
- [React Hooks Rules](https://react.dev/reference/rules/rules-of-hooks)
- [React fast refresh](https://vitejs.dev/guide/hmr.html)

---

**Estimated Time**: 1-2 hours for all frontend fixes

Would you like me to fix these automatically for you?
