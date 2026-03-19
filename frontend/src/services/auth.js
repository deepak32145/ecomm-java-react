import { setAuthToken } from './api';

const TOKEN_KEY = 'myntra_clone_token';

export function getToken() {
  return localStorage.getItem(TOKEN_KEY);
}

export function setToken(token) {
  if (token) {
    localStorage.setItem(TOKEN_KEY, token);
    setAuthToken(token);
  } else {
    localStorage.removeItem(TOKEN_KEY);
    setAuthToken(null);
  }
}

export function isLoggedIn() {
  return Boolean(getToken());
}

export function logout() {
  setToken(null);
}

// Initialize token on load
setAuthToken(getToken());
