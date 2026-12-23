import React, { useEffect } from "react";
import { Routes, Route, Navigate } from "react-router";
import { useDispatch, useSelector } from "react-redux";

// Auth and Store Routes
import AuthRoutes from "./routes/AuthRoutes";
import StoreRoutes from "./routes/StoreRoutes";
import BranchManagerRoutes from "./routes/BranchManagerRoutes";
import { getUserProfile, logout } from "./Redux Toolkit/features/user/userThunks";
import Landing from "./pages/common/Landing/Landing";
import CashierRoutes from "./routes/CashierRoutes";
import Onboarding from "./pages/onboarding/Onboarding";
import { getStoreByAdmin } from "./Redux Toolkit/features/store/storeThunks";
import SuperAdminRoutes from "./routes/SuperAdminRoutes";
import PageNotFound from "./pages/common/PageNotFound";
import ChatBot from "./components/chatbot/ChatBot";
import { isTokenExpired, getTokenTimeRemaining } from "./utils/jwtUtils";

const App = () => {
  const dispatch = useDispatch();
  const { userProfile } = useSelector((state) => state.user);
  const { store } = useSelector((state) => state.store);

  // Initialize user profile and handle token expiration on app mount
  useEffect(() => {
    const jwt = localStorage.getItem("jwt");
    if (jwt) {
      // Check if token is already expired
      if (isTokenExpired(jwt)) {
        console.warn("Token has expired, logging out user");
        localStorage.removeItem("jwt");
        dispatch(logout());
        return;
      }

      // Token is valid, fetch user profile
      dispatch(getUserProfile(jwt));

      // Set up auto-logout when token expires
      const timeRemaining = getTokenTimeRemaining(jwt);
      if (timeRemaining > 0) {
        // Add buffer of 10 seconds before actual expiration
        const logoutTimeout = setTimeout(() => {
          console.warn("Token expiration triggered auto-logout");
          localStorage.removeItem("jwt");
          dispatch(logout());
        }, (timeRemaining - 10) * 1000);

        // Cleanup timeout on unmount
        return () => clearTimeout(logoutTimeout);
      }
    }
  }, [dispatch]);

  useEffect(() => {
    if (userProfile && userProfile.role === "ROLE_STORE_ADMIN") {
      dispatch(getStoreByAdmin(userProfile.jwt));
    }
  }, [dispatch, userProfile]);

  let content;

  // console.log("state ", user)

  if (userProfile && userProfile.role) {
    // User is logged in
    if (userProfile.role === "ROLE_ADMIN") {
      content = (
        <Routes>
          <Route path="/" element={<Navigate to="/super-admin" replace />} />
          <Route path="/auth/login" element={<Navigate to="/super-admin" replace />} />
          <Route path="/super-admin/*" element={<SuperAdminRoutes />} />
          <Route
            path="*"
            element={<PageNotFound/>}
          />
        </Routes>
      );
    } else if (userProfile.role === "ROLE_BRANCH_CASHIER") {
      content = (
        <Routes>
          <Route path="/" element={<Navigate to="/cashier" replace />} />
          <Route path="/auth/login" element={<Navigate to="/cashier" replace />} />
          <Route path="/cashier/*" element={<CashierRoutes />} />
          <Route
            path="*"
            element={<PageNotFound/>}
          />
        </Routes>
      );
    } else if (
      userProfile.role === "ROLE_STORE_ADMIN" ||
      userProfile.role === "ROLE_STORE_MANAGER"
    ) {
      // console.log("get inside", store);
      if (!store) {
        // console.log("get inside 1");
        content = (
          <Routes>
            <Route path="/" element={<Navigate to="/auth/onboarding" replace />} />
            <Route path="/auth/login" element={<Navigate to="/auth/onboarding" replace />} />
            <Route path="/auth/onboarding" element={<Onboarding />} />
            <Route
              path="*"
              element={<PageNotFound/>}
            />
          </Routes>
        );
      } else {
        // console.log("get inside 2");
        content = (
          <Routes>
            <Route path="/" element={<Navigate to="/store" replace />} />
            <Route path="/auth/login" element={<Navigate to="/store" replace />} />
            <Route path="/store/*" element={<StoreRoutes />} />
            <Route
              path="*"
              element={<PageNotFound/>}
            />
          </Routes>
        );
      }
    } else if (
      userProfile.role === "ROLE_BRANCH_MANAGER" ||
      userProfile.role === "ROLE_BRANCH_ADMIN"
    ) {
      content = (
        <Routes>
          <Route path="/" element={<Navigate to="/branch" replace />} />
          <Route path="/auth/login" element={<Navigate to="/branch" replace />} />
          <Route path="/branch/*" element={<BranchManagerRoutes />} />
          <Route
            path="*"
            element={<PageNotFound/>}
          />
        </Routes>
      );
    } else {
      // Unknown role, redirect to landing or error page
      content = (
        <Routes>
          <Route path="/" element={<Landing />} />
          <Route
            path="*"
            element={ <PageNotFound/>}
          />
        </Routes>
      );
    }
  } else {
    // User is not logged in, show landing page and auth routes
    content = (
      <Routes>
        <Route path="/" element={<Landing />} />
        <Route path="/auth/*" element={<AuthRoutes />} />
        <Route
          path="*"
          element={
          <PageNotFound/>
          }
        />
      </Routes>
    );
  }

  return (
    <>
      {content}
      <ChatBot />
    </>
  );
};

export default App;
