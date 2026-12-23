/**
 * JWT Token Utility Functions
 * Handles JWT token validation, expiration checks, and decoding
 */

/**
 * Decode JWT token without verification
 * @param {string} token - JWT token to decode
 * @returns {object|null} Decoded token payload or null if invalid
 */
export function decodeJWT(token) {
  try {
    if (!token || typeof token !== 'string') {
      return null;
    }

    const parts = token.split('.');
    if (parts.length !== 3) {
      console.warn('Invalid JWT format: expected 3 parts');
      return null;
    }

    // Decode the payload (second part)
    const decoded = JSON.parse(atob(parts[1]));
    return decoded;
  } catch (error) {
    console.error('Error decoding JWT:', error.message);
    return null;
  }
}

/**
 * Check if JWT token is expired
 * @param {string} token - JWT token to check
 * @returns {boolean} true if token is expired or invalid, false otherwise
 */
export function isTokenExpired(token) {
  if (!token || typeof token !== 'string') {
    return true;
  }

  try {
    const decoded = decodeJWT(token);

    if (!decoded) {
      return true;
    }

    // Check if token has exp claim
    if (!decoded.exp) {
      console.warn('Token does not have exp claim');
      return true;
    }

    // Current time in seconds
    const currentTime = Math.floor(Date.now() / 1000);

    // Compare current time with token expiration time
    // Add 60 second buffer to logout before actual expiration
    const buffer = 60;
    const isExpired = currentTime > (decoded.exp + buffer);

    if (isExpired) {
      console.warn('Token has expired');
    }

    return isExpired;
  } catch (error) {
    console.error('Error checking token expiration:', error.message);
    return true;
  }
}

/**
 * Get remaining time until token expires (in seconds)
 * @param {string} token - JWT token
 * @returns {number} Seconds remaining, or 0 if already expired
 */
export function getTokenTimeRemaining(token) {
  if (!token || typeof token !== 'string') {
    return 0;
  }

  try {
    const decoded = decodeJWT(token);

    if (!decoded || !decoded.exp) {
      return 0;
    }

    const currentTime = Math.floor(Date.now() / 1000);
    const timeRemaining = decoded.exp - currentTime;

    return Math.max(0, timeRemaining);
  } catch (error) {
    console.error('Error calculating token remaining time:', error.message);
    return 0;
  }
}

/**
 * Validate JWT token format
 * @param {string} token - Token to validate
 * @returns {boolean} true if token format is valid
 */
export function isValidJWTFormat(token) {
  if (!token || typeof token !== 'string') {
    return false;
  }

  const parts = token.split('.');
  if (parts.length !== 3) {
    return false;
  }

  // Check if all parts are valid base64
  for (let part of parts) {
    try {
      // Check if it's valid base64 by trying to decode
      atob(part);
    } catch {
      return false;
    }
  }

  return true;
}

/**
 * Get token expiration date
 * @param {string} token - JWT token
 * @returns {Date|null} Expiration date or null if invalid
 */
export function getTokenExpirationDate(token) {
  if (!token || typeof token !== 'string') {
    return null;
  }

  try {
    const decoded = decodeJWT(token);

    if (!decoded || !decoded.exp) {
      return null;
    }

    // exp is in seconds, convert to milliseconds
    return new Date(decoded.exp * 1000);
  } catch (error) {
    console.error('Error getting token expiration date:', error.message);
    return null;
  }
}
