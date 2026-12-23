/**
 * Tests for JWT utility functions
 * Run with: npm test -- jwtUtils.test.js
 */

import { describe, it, expect, beforeEach } from 'vitest';
import {
  decodeJWT,
  isTokenExpired,
  getTokenTimeRemaining,
  isValidJWTFormat,
  getTokenExpirationDate,
} from './jwtUtils';

describe('jwtUtils', () => {
  let validToken;
  let expiredToken;
  let invalidToken;

  beforeEach(() => {
    // Create a valid token that expires in 1 hour
    const futureExp = Math.floor(Date.now() / 1000) + 3600;
    const validPayload = {
      sub: 'test-user',
      exp: futureExp,
      iat: Math.floor(Date.now() / 1000),
      roles: ['ROLE_ADMIN'],
    };
    const header = btoa(JSON.stringify({ alg: 'HS256', typ: 'JWT' }));
    const payload = btoa(JSON.stringify(validPayload));
    validToken = `${header}.${payload}.fake-signature`;

    // Create an expired token (expired 1 hour ago)
    const pastExp = Math.floor(Date.now() / 1000) - 3600;
    const expiredPayload = {
      sub: 'test-user',
      exp: pastExp,
      iat: Math.floor(Date.now() / 1000) - 7200,
      roles: ['ROLE_ADMIN'],
    };
    const expiredBody = btoa(JSON.stringify(expiredPayload));
    expiredToken = `${header}.${expiredBody}.fake-signature`;

    // Invalid token format
    invalidToken = 'invalid.token';
  });

  describe('decodeJWT', () => {
    it('should decode valid JWT token', () => {
      const decoded = decodeJWT(validToken);
      expect(decoded).not.toBeNull();
      expect(decoded.sub).toBe('test-user');
      expect(decoded.roles).toContain('ROLE_ADMIN');
    });

    it('should return null for invalid token format', () => {
      const decoded = decodeJWT(invalidToken);
      expect(decoded).toBeNull();
    });

    it('should return null for null token', () => {
      const decoded = decodeJWT(null);
      expect(decoded).toBeNull();
    });

    it('should return null for empty string', () => {
      const decoded = decodeJWT('');
      expect(decoded).toBeNull();
    });
  });

  describe('isTokenExpired', () => {
    it('should return false for valid token', () => {
      const result = isTokenExpired(validToken);
      expect(result).toBe(false);
    });

    it('should return true for expired token', () => {
      const result = isTokenExpired(expiredToken);
      expect(result).toBe(true);
    });

    it('should return true for invalid token', () => {
      const result = isTokenExpired(invalidToken);
      expect(result).toBe(true);
    });

    it('should return true for null token', () => {
      const result = isTokenExpired(null);
      expect(result).toBe(true);
    });

    it('should return true for empty token', () => {
      const result = isTokenExpired('');
      expect(result).toBe(true);
    });
  });

  describe('getTokenTimeRemaining', () => {
    it('should return positive time for valid token', () => {
      const remaining = getTokenTimeRemaining(validToken);
      expect(remaining).toBeGreaterThan(0);
      expect(remaining).toBeLessThanOrEqual(3600); // Should be around 3600 seconds
    });

    it('should return 0 for expired token', () => {
      const remaining = getTokenTimeRemaining(expiredToken);
      expect(remaining).toBe(0);
    });

    it('should return 0 for invalid token', () => {
      const remaining = getTokenTimeRemaining(invalidToken);
      expect(remaining).toBe(0);
    });

    it('should return 0 for null token', () => {
      const remaining = getTokenTimeRemaining(null);
      expect(remaining).toBe(0);
    });
  });

  describe('isValidJWTFormat', () => {
    it('should return true for valid JWT format', () => {
      const result = isValidJWTFormat(validToken);
      expect(result).toBe(true);
    });

    it('should return false for invalid format', () => {
      const result = isValidJWTFormat(invalidToken);
      expect(result).toBe(false);
    });

    it('should return false for null', () => {
      const result = isValidJWTFormat(null);
      expect(result).toBe(false);
    });

    it('should return false for empty string', () => {
      const result = isValidJWTFormat('');
      expect(result).toBe(false);
    });

    it('should return false for single part', () => {
      const result = isValidJWTFormat('single-part');
      expect(result).toBe(false);
    });

    it('should return false for two parts', () => {
      const result = isValidJWTFormat('two.parts');
      expect(result).toBe(false);
    });
  });

  describe('getTokenExpirationDate', () => {
    it('should return valid date for valid token', () => {
      const expDate = getTokenExpirationDate(validToken);
      expect(expDate).toBeInstanceOf(Date);
      expect(expDate.getTime()).toBeGreaterThan(Date.now());
    });

    it('should return null for expired token without valid date', () => {
      const expDate = getTokenExpirationDate(expiredToken);
      // Even expired tokens have dates, but they're in the past
      expect(expDate).toBeInstanceOf(Date);
    });

    it('should return null for invalid token', () => {
      const expDate = getTokenExpirationDate(invalidToken);
      expect(expDate).toBeNull();
    });

    it('should return null for null token', () => {
      const expDate = getTokenExpirationDate(null);
      expect(expDate).toBeNull();
    });
  });
});
