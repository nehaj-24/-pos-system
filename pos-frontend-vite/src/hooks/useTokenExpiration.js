/**
 * Custom hook for handling JWT token expiration
 * Automatically logs out user when token expires
 */

import { useEffect } from 'react';
import { useDispatch } from 'react-redux';
import { logout } from '../Redux Toolkit/features/user/userThunks';
import { isTokenExpired, getTokenTimeRemaining } from '../utils/jwtUtils';

/**
 * Hook to monitor and handle JWT token expiration
 * @param {string} token - JWT token to monitor (from localStorage)
 * @param {number} bufferSeconds - Seconds before expiration to logout (default: 60)
 */
export function useTokenExpiration(token, bufferSeconds = 60) {
  const dispatch = useDispatch();

  useEffect(() => {
    if (!token) {
      return;
    }

    // Check if token is already expired
    if (isTokenExpired(token)) {
      console.warn('[useTokenExpiration] Token is already expired');
      localStorage.removeItem('jwt');
      dispatch(logout());
      return;
    }

    // Calculate time until expiration
    const timeRemaining = getTokenTimeRemaining(token);
    
    if (timeRemaining <= 0) {
      console.warn('[useTokenExpiration] Token has no remaining time');
      localStorage.removeItem('jwt');
      dispatch(logout());
      return;
    }

    // Set timeout to logout before token actually expires
    const timeoutDuration = Math.max((timeRemaining - bufferSeconds) * 1000, 0);
    
    console.log(
      `[useTokenExpiration] Token will expire in ${timeRemaining}s, logout in ${timeoutDuration / 1000}s`
    );

    const timeoutId = setTimeout(() => {
      console.warn('[useTokenExpiration] Token expiration triggered, logging out');
      localStorage.removeItem('jwt');
      dispatch(logout());
      // Optionally show a notification to user
      window.dispatchEvent(
        new CustomEvent('tokenExpired', {
          detail: { message: 'Your session has expired. Please log in again.' },
        })
      );
    }, timeoutDuration);

    // Cleanup timeout on unmount or when token changes
    return () => {
      clearTimeout(timeoutId);
    };
  }, [token, bufferSeconds, dispatch]);
}

export default useTokenExpiration;
