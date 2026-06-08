Here is your complete workflow integration prompt. Copy and paste the entire block.

---

```
You are a senior React.js engineer. Fix and establish the
complete application workflow for "Protiker" — connecting
the already-built frontend pages (chat, login, signup,
dashboard) with the already-built Spring Boot backend
(auth APIs + chatbot RAG APIs).

Read every section fully before changing any file.
Do NOT rebuild pages from scratch. Only wire them together.

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
WHAT IS ALREADY BUILT — DO NOT REBUILD
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Frontend pages (already exist):
  ChatPage.jsx          → /chat (AI Legal Guidance)
  LoginPage.jsx         → /login
  SignupPage.jsx        → /signup
  DashboardPage.jsx     → /dashboard
  DocumentsPage.jsx     → /documents (and sub-routes)

Backend APIs (already running at localhost:8080):
  POST /api/auth/signup   → register new user
  POST /api/auth/login    → login, returns JWT
  GET  /api/auth/me       → get current user from JWT
  POST /api/chat/session  → create chat session
  POST /api/chat/message  → send message, get AI response
  POST /api/chat/session/{id}/save → save case log
  GET  /api/chat/session/{id}/pdf  → download PDF

Your ONLY job is:
  1. Fix App.jsx routing
  2. Build AuthContext correctly
  3. Build the session token system
  4. Fix Axios instance with interceptors
  5. Fix each existing page to use real auth state
  6. Establish the correct navigation flow

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
THE CORRECT APPLICATION WORKFLOW
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

SCENARIO 1 — Brand new visitor (no session, no JWT):
  1. Lands on "/" → redirected to "/chat"
  2. ChatPage loads in ANONYMOUS mode
     - Full chat UI visible and usable
     - A session_token (UUID) is auto-generated
       and stored in localStorage
     - User can chat with Proti freely
     - TopBar shows "লগইন করুন" button (no avatar)
  3. User clicks "লগইন করুন"
     - Saved intended destination in state
     - Navigated to "/login"
  4. User logs in successfully
     - JWT + user info stored
     - Navigated back to "/chat"
     - TopBar now shows user avatar + name
     - Chat history from anonymous session
       is preserved (same session_token sent
       to backend on signup, backend links it)
  5. User can now also access:
     "/dashboard", "/documents", etc.

SCENARIO 2 — Returning logged-in user:
  1. Opens browser → lands on "/"
  2. App checks localStorage for JWT
  3. JWT found → calls GET /api/auth/me
  4. Valid response → user restored silently
  5. Redirected to "/chat" (or last route)
  6. TopBar shows user name + avatar

SCENARIO 3 — Returning anonymous user:
  1. Opens browser → lands on "/"
  2. App checks localStorage for JWT → none found
  3. session_token found in localStorage → reused
  4. Lands on "/chat" in anonymous mode
  5. Same chat history available if backend supports it

SCENARIO 4 — Expired JWT:
  1. User has old JWT in localStorage
  2. App calls GET /api/auth/me → 401 response
  3. JWT cleared from localStorage automatically
  4. User treated as anonymous
  5. Lands on "/chat" in anonymous mode
  6. No error shown — silent graceful degradation

SCENARIO 5 — User tries to access protected route:
  Protected routes: /dashboard, /documents,
                    /documents/new, /documents/*
  1. Anonymous user navigates to "/dashboard"
  2. App detects no JWT (not authenticated)
  3. Saves intended path: "/dashboard"
  4. Redirects to "/login"
  5. After login: redirects to "/dashboard"
     (not always to /chat)

SCENARIO 6 — Authenticated user visits /login:
  1. User is already logged in
  2. Navigates to "/login" or "/signup"
  3. Immediately redirected to "/chat"
  4. Login/signup not shown to authenticated users

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE 1 — src/utils/storage.js
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

/**
 * Centralized localStorage manager for Protiker.
 * All storage keys in one place. Never use
 * localStorage directly anywhere else.
 */

const KEYS = {
  JWT           : 'protiker_jwt',
  USER          : 'protiker_user',
  SESSION_TOKEN : 'protiker_session_token',
  INTENDED_PATH : 'protiker_intended_path',
  DOC_SESSION   : 'protiker_doc_session',
  LANGUAGE      : 'protiker_language'
}

/**
 * Get or create the anonymous session token.
 * Always returns a valid UUID string.
 * Never returns null.
 */
export const getSessionToken = () => {
  let token = localStorage.getItem(KEYS.SESSION_TOKEN)
  if (!token) {
    token = crypto.randomUUID()
    localStorage.setItem(KEYS.SESSION_TOKEN, token)
  }
  return token
}

/**
 * Save JWT and user object after successful auth.
 */
export const saveAuth = (jwt, user) => {
  localStorage.setItem(KEYS.JWT, jwt)
  localStorage.setItem(KEYS.USER, JSON.stringify(user))
}

/**
 * Get stored JWT. Returns null if not found.
 */
export const getJwt = () =>
  localStorage.getItem(KEYS.JWT)

/**
 * Get stored user object. Returns null if not found.
 */
export const getStoredUser = () => {
  const raw = localStorage.getItem(KEYS.USER)
  try { return raw ? JSON.parse(raw) : null }
  catch { return null }
}

/**
 * Clear only auth data. Keep session_token so
 * anonymous chat history is preserved.
 */
export const clearAuth = () => {
  localStorage.removeItem(KEYS.JWT)
  localStorage.removeItem(KEYS.USER)
}

/**
 * Save the path the user was trying to reach
 * before being redirected to login.
 */
export const saveIntendedPath = (path) =>
  localStorage.setItem(KEYS.INTENDED_PATH, path)

/**
 * Get and immediately clear the intended path.
 * Returns '/chat' as default fallback.
 */
export const consumeIntendedPath = () => {
  const path = localStorage.getItem(KEYS.INTENDED_PATH)
  localStorage.removeItem(KEYS.INTENDED_PATH)
  return path || '/chat'
}

/**
 * Save preferred language.
 */
export const saveLanguage = (lang) =>
  localStorage.setItem(KEYS.LANGUAGE, lang)

export const getLanguage = () =>
  localStorage.getItem(KEYS.LANGUAGE) || 'bn'

export default {
  getSessionToken,
  saveAuth,
  getJwt,
  getStoredUser,
  clearAuth,
  saveIntendedPath,
  consumeIntendedPath,
  saveLanguage,
  getLanguage
}

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE 2 — src/services/api.js
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

/**
 * Axios instance for all Protiker API calls.
 * Automatically attaches JWT and session token.
 * Handles 401 silently and 500 with toast.
 */

import axios from 'axios'
import storage from '../utils/storage'

const api = axios.create({
  baseURL: process.env.REACT_APP_API_URL
            || 'http://localhost:8080/api',
  timeout: 30000,
  headers: { 'Content-Type': 'application/json' }
})

/* ── REQUEST INTERCEPTOR ── */
api.interceptors.request.use(
  (config) => {
    const jwt = storage.getJwt()
    if (jwt) {
      config.headers['Authorization'] = `Bearer ${jwt}`
    }
    config.headers['X-Session-Token'] =
      storage.getSessionToken()
    return config
  },
  (error) => Promise.reject(error)
)

/* ── RESPONSE INTERCEPTOR ── */
api.interceptors.response.use(
  (response) => response.data,

  (error) => {
    const status = error?.response?.status

    if (status === 401) {
      storage.clearAuth()
      /* Do NOT redirect here — let AuthContext handle it.
         Just reject so the caller can react. */
    }

    if (status >= 500) {
      /* Dispatch a custom event for a global toast.
         The App-level error boundary listens for this. */
      window.dispatchEvent(new CustomEvent('protiker:api-error', {
        detail: {
          message: 'সার্ভারে সমস্যা হয়েছে। পরে চেষ্টা করুন।'
        }
      }))
    }

    return Promise.reject(error)
  }
)

export default api

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE 3 — src/services/authService.js
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

/**
 * All authentication API calls.
 * Returns response.data directly (api.js unwraps).
 */

import api from './api'
import storage from '../utils/storage'

/**
 * Login with email and password.
 * @param {string} email
 * @param {string} password
 * @returns {Promise<AuthResponse>}
 */
export const login = async (email, password) => {
  const data = await api.post('/auth/login', {
    email,
    password
  })
  return data
}

/**
 * Register a new account.
 * Sends the existing session_token so the backend
 * can link any anonymous chat history to this user.
 * @param {SignupPayload} payload
 * @returns {Promise<AuthResponse>}
 */
export const signup = async (payload) => {
  const data = await api.post('/auth/signup', {
    ...payload,
    sessionToken: storage.getSessionToken()
  })
  return data
}

/**
 * Fetch the currently logged-in user.
 * Used on app load to restore session.
 * Throws 401 if JWT is expired or invalid.
 * @returns {Promise<User>}
 */
export const getCurrentUser = async () => {
  const data = await api.get('/auth/me')
  return data
}

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE 4 — src/services/chatService.js
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

/**
 * All chat API calls for Feature 1.
 */

import api from './api'

/**
 * Create a new chat session.
 * Works for both anonymous and authenticated users.
 * The session_token is attached automatically by
 * the Axios interceptor.
 * @returns {Promise<{sessionId: string}>}
 */
export const createSession = async () => {
  const data = await api.post('/chat/session')
  return data
}

/**
 * Send a user message and get Proti's response.
 * @param {string} sessionId
 * @param {string} content
 * @param {"text"|"voice"|"quick_chip"} inputMode
 * @param {"bn"|"en"|"mixed"} language
 * @returns {Promise<ChatMessageResponse>}
 */
export const sendMessage = async (
  sessionId,
  content,
  inputMode = 'text',
  language = 'bn'
) => {
  const data = await api.post('/chat/message', {
    sessionId,
    content,
    inputMode,
    language
  })
  return data
}

/**
 * Save the current session as a Case Log.
 * Requires authentication (JWT attached by interceptor).
 * @param {string} sessionId
 * @returns {Promise<{saved: boolean}>}
 */
export const saveSession = async (sessionId) => {
  const data = await api.post(
    `/chat/session/${sessionId}/save`
  )
  return data
}

/**
 * Download the PDF summary of a session.
 * Returns a Blob for download.
 * @param {string} sessionId
 * @returns {Promise<Blob>}
 */
export const downloadPdf = async (sessionId) => {
  const response = await api.get(
    `/chat/session/${sessionId}/pdf`,
    { responseType: 'blob' }
  )
  return response
}

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE 5 — src/context/AuthContext.jsx
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

/**
 * Global authentication state for Protiker.
 *
 * Provides:
 *   user           — current user object or null
 *   isAuthenticated— boolean
 *   isLoading      — true during initial session restore
 *   login()        — authenticate and store JWT
 *   signup()       — register and store JWT
 *   logout()       — clear auth and go to /chat
 *
 * On mount: tries to restore session from localStorage.
 * If JWT exists but /me returns 401: clears silently.
 */

import React, {
  createContext,
  useContext,
  useReducer,
  useEffect,
  useCallback
} from 'react'
import { useNavigate } from 'react-router-dom'
import storage from '../utils/storage'
import * as authService from '../services/authService'

/* ── STATE ── */
const initialState = {
  user          : null,
  isAuthenticated: false,
  isLoading     : true   /* true until first /me check done */
}

/* ── REDUCER ── */
const authReducer = (state, action) => {
  switch (action.type) {

    case 'AUTH_SUCCESS':
      return {
        ...state,
        user           : action.payload,
        isAuthenticated: true,
        isLoading      : false
      }

    case 'AUTH_FAILURE':
    case 'LOGOUT':
      return {
        ...state,
        user           : null,
        isAuthenticated: false,
        isLoading      : false
      }

    case 'SET_LOADING':
      return { ...state, isLoading: action.payload }

    default:
      return state
  }
}

/* ── CONTEXT ── */
const AuthContext = createContext(null)

/* ── PROVIDER ── */
export const AuthProvider = ({ children }) => {
  const [state, dispatch] = useReducer(
    authReducer,
    initialState
  )
  const navigate = useNavigate()

  /* ── RESTORE SESSION ON APP LOAD ── */
  useEffect(() => {
    const restoreSession = async () => {
      const jwt = storage.getJwt()

      if (!jwt) {
        /* No JWT — anonymous mode */
        dispatch({ type: 'AUTH_FAILURE' })
        return
      }

      try {
        /* JWT exists — verify it with backend */
        const response = await authService.getCurrentUser()
        const user = response?.data || response

        dispatch({ type: 'AUTH_SUCCESS', payload: user })
      } catch (error) {
        /* JWT invalid or expired — clear silently */
        storage.clearAuth()
        dispatch({ type: 'AUTH_FAILURE' })
      }
    }

    restoreSession()
  }, [])

  /* ── LOGIN ── */
  const login = useCallback(async (email, password) => {
    dispatch({ type: 'SET_LOADING', payload: true })

    try {
      const response = await authService.login(
        email, password
      )
      const { token, ...user } = response?.data || response

      storage.saveAuth(token, user)
      dispatch({ type: 'AUTH_SUCCESS', payload: user })

      /* Go to intended path or /chat */
      const destination = storage.consumeIntendedPath()
      navigate(destination, { replace: true })

      return { success: true }

    } catch (error) {
      dispatch({ type: 'SET_LOADING', payload: false })
      const message = error?.response?.data?.message
        || 'ইমেইল বা পাসওয়ার্ড সঠিক নয়।'
      return { success: false, message }
    }
  }, [navigate])

  /* ── SIGNUP ── */
  const signup = useCallback(async (payload) => {
    dispatch({ type: 'SET_LOADING', payload: true })

    try {
      const response = await authService.signup(payload)
      const { token, ...user } = response?.data || response

      storage.saveAuth(token, user)
      dispatch({ type: 'AUTH_SUCCESS', payload: user })

      /* Signup always goes to /chat */
      navigate('/chat', { replace: true })

      return { success: true }

    } catch (error) {
      dispatch({ type: 'SET_LOADING', payload: false })
      const message = error?.response?.data?.message
        || 'অ্যাকাউন্ট তৈরি করা সম্ভব হয়নি।'
      return { success: false, message }
    }
  }, [navigate])

  /* ── LOGOUT ── */
  const logout = useCallback(() => {
    storage.clearAuth()
    dispatch({ type: 'LOGOUT' })
    navigate('/chat', { replace: true })
  }, [navigate])

  /* ── ANONYMOUS CONTINUE ── */
  const continueAnonymously = useCallback(() => {
    /* Ensure session token exists */
    storage.getSessionToken()
    navigate('/chat', { replace: true })
  }, [navigate])

  const value = {
    user            : state.user,
    isAuthenticated : state.isAuthenticated,
    isLoading       : state.isLoading,
    login,
    signup,
    logout,
    continueAnonymously
  }

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  )
}

/* ── HOOK ── */
export const useAuth = () => {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error(
      'useAuth must be used inside AuthProvider'
    )
  }
  return context
}

export default AuthContext

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE 6 — src/components/routing/ProtectedRoute.jsx
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

/**
 * Wraps routes that require authentication.
 * If not authenticated: saves intended path,
 * redirects to /login.
 * While loading: shows full-screen spinner.
 */

import React from 'react'
import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import storage from '../../utils/storage'

const ProtectedRoute = ({ children }) => {
  const { isAuthenticated, isLoading } = useAuth()
  const location = useLocation()

  if (isLoading) {
    return <ProtikerLoadingScreen />
  }

  if (!isAuthenticated) {
    /* Save where they were trying to go */
    storage.saveIntendedPath(location.pathname)
    return <Navigate to="/login" replace />
  }

  return children
}

/**
 * Full-screen loading spinner shown while
 * AuthContext checks the stored JWT on mount.
 */
const ProtikerLoadingScreen = () => (
  <div style={{
    display        : 'flex',
    flexDirection  : 'column',
    alignItems     : 'center',
    justifyContent : 'center',
    height         : '100vh',
    background     : '#F4F6F8',
    gap            : '20px'
  }}>
    <div style={{
      width          : '56px',
      height         : '56px',
      background     : '#E1F5EE',
      borderRadius   : '16px',
      display        : 'flex',
      alignItems     : 'center',
      justifyContent : 'center',
      fontSize       : '22px',
      fontFamily     : "'Hind Siliguri', sans-serif",
      fontWeight     : 600,
      color          : '#0F6E56'
    }}>
      প্র
    </div>

    <div style={{
      width          : '32px',
      height         : '32px',
      border         : '3px solid #E1F5EE',
      borderTopColor : '#1D9E75',
      borderRadius   : '50%',
      animation      : 'protikerSpin 0.7s linear infinite'
    }}/>

    <style>{`
      @keyframes protikerSpin {
        to { transform: rotate(360deg); }
      }
    `}</style>

    <p style={{
      fontFamily : "'Hind Siliguri', sans-serif",
      fontSize   : '14px',
      color      : '#888780',
      margin     : 0
    }}>
      লোড হচ্ছে...
    </p>
  </div>
)

export default ProtectedRoute

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE 7 — src/components/routing/PublicRoute.jsx
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

/**
 * Wraps routes that should NOT be accessible
 * when already authenticated (login, signup).
 * If authenticated: redirects to /chat.
 */

import React from 'react'
import { Navigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'

const PublicRoute = ({ children }) => {
  const { isAuthenticated, isLoading } = useAuth()

  /* Wait for auth check before deciding */
  if (isLoading) return null

  if (isAuthenticated) {
    return <Navigate to="/chat" replace />
  }

  return children
}

export default PublicRoute

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE 8 — src/App.jsx (FULL REPLACEMENT)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

/**
 * Root application component.
 * Defines all routes and wraps with AuthProvider.
 */

import React, { useEffect, useState } from 'react'
import {
  BrowserRouter,
  Routes,
  Route,
  Navigate
} from 'react-router-dom'

import { AuthProvider } from './context/AuthContext'
import ProtectedRoute  from './components/routing/ProtectedRoute'
import PublicRoute     from './components/routing/PublicRoute'

/* Pages — already built */
import ChatPage         from './pages/ChatPage'
import LoginPage        from './pages/LoginPage'
import SignupPage       from './pages/SignupPage'
import DashboardPage    from './pages/DashboardPage'
import DocumentsPage    from './pages/DocumentsPage'
import NewDocumentPage  from './pages/NewDocumentPage'
import DocumentFormPage from './pages/DocumentFormPage'
import DocumentDetailPage from './pages/DocumentDetailPage'

/* Global error toast */
import GlobalErrorToast from './components/common/GlobalErrorToast'

const App = () => {
  return (
    <BrowserRouter>
      {/*
        AuthProvider must be INSIDE BrowserRouter
        because it uses useNavigate internally.
      */}
      <AuthProvider>
        <GlobalErrorToast />
        <Routes>

          {/* ── ROOT → CHAT ── */}
          <Route
            path="/"
            element={<Navigate to="/chat" replace />}
          />

          {/* ── PUBLIC: accessible by anyone ── */}
          {/*
            /chat is intentionally PUBLIC.
            Anonymous users can use the chatbot.
            Auth state is read inside ChatPage
            to show/hide the login button.
          */}
          <Route path="/chat" element={<ChatPage />} />

          {/* ── AUTH: only for non-authenticated ── */}
          <Route
            path="/login"
            element={
              <PublicRoute>
                <LoginPage />
              </PublicRoute>
            }
          />
          <Route
            path="/signup"
            element={
              <PublicRoute>
                <SignupPage />
              </PublicRoute>
            }
          />

          {/* ── PROTECTED: require JWT ── */}
          <Route
            path="/dashboard"
            element={
              <ProtectedRoute>
                <DashboardPage />
              </ProtectedRoute>
            }
          />

          <Route
            path="/documents"
            element={
              <ProtectedRoute>
                <DocumentsPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/documents/new"
            element={
              <ProtectedRoute>
                <NewDocumentPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/documents/create/:templateSlug"
            element={
              <ProtectedRoute>
                <DocumentFormPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/documents/:id"
            element={
              <ProtectedRoute>
                <DocumentDetailPage />
              </ProtectedRoute>
            }
          />

          {/* ── 404 FALLBACK ── */}
          <Route
            path="*"
            element={<Navigate to="/chat" replace />}
          />

        </Routes>
      </AuthProvider>
    </BrowserRouter>
  )
}

export default App

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE 9 — src/components/common/GlobalErrorToast.jsx
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

/**
 * Listens for 'protiker:api-error' events dispatched
 * by the Axios interceptor on 5xx errors.
 * Shows a dismissible Bengali error toast.
 */

import React, { useState, useEffect } from 'react'

const GlobalErrorToast = () => {
  const [message, setMessage] = useState(null)
  const [visible, setVisible] = useState(false)

  useEffect(() => {
    const handler = (e) => {
      setMessage(e.detail.message)
      setVisible(true)
      setTimeout(() => setVisible(false), 4000)
    }
    window.addEventListener('protiker:api-error', handler)
    return () =>
      window.removeEventListener('protiker:api-error', handler)
  }, [])

  if (!visible) return null

  return (
    <div style={{
      position     : 'fixed',
      top          : '24px',
      right        : '24px',
      zIndex       : 9999,
      background   : '#FCEBEB',
      border       : '1px solid rgba(226,75,74,0.25)',
      borderRadius : '12px',
      padding      : '14px 20px',
      display      : 'flex',
      alignItems   : 'center',
      gap          : '12px',
      boxShadow    : '0 8px 24px rgba(0,0,0,0.12)',
      maxWidth     : '360px',
      animation    : 'toastIn 300ms ease-out'
    }}>
      <span style={{ fontSize: '18px' }}>⚠️</span>
      <p style={{
        fontFamily : "'Hind Siliguri', sans-serif",
        fontSize   : '14px',
        color      : '#A32D2D',
        margin     : 0,
        flex       : 1,
        lineHeight : 1.55
      }}>
        {message}
      </p>
      <button
        onClick={() => setVisible(false)}
        style={{
          background : 'none',
          border     : 'none',
          cursor     : 'pointer',
          color      : '#A32D2D',
          fontSize   : '18px',
          lineHeight : 1,
          padding    : 0
        }}
        aria-label="বন্ধ করুন"
      >
        ×
      </button>
      <style>{`
        @keyframes toastIn {
          from { opacity: 0; transform: translateX(20px); }
          to   { opacity: 1; transform: translateX(0); }
        }
      `}</style>
    </div>
  )
}

export default GlobalErrorToast

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
CHANGES TO EXISTING PAGES
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Make ONLY the minimum changes needed to wire auth.
Do NOT redesign or restructure these pages.

── ChatPage.jsx ──

1. Import useAuth at the top:
   import { useAuth } from '../context/AuthContext'

2. Inside the component:
   const { isAuthenticated, user, logout } = useAuth()

3. In the TopBar / Header area:
   IF isAuthenticated:
     Show user avatar circle (first letter of user.name)
       40px circle, background #1D9E75, white text
     Show user.name truncated (max 14 chars)
       Inter 13px weight 500 white
     Show logout icon button (LogOut lucide 16px)
       On click: call logout()
     Show "ড্যাশবোর্ড" link button → navigate('/dashboard')

   IF NOT isAuthenticated:
     Show "লগইন করুন" button:
       Background: rgba(255,255,255,0.15)
       Border: 1px solid rgba(255,255,255,0.25)
       Border-radius: 8px, padding: 7px 16px
       Font: Hind Siliguri 13px white
       Hover: background rgba(255,255,255,0.25)
       On click: navigate('/login')

4. Import chatService and replace any mock API calls:
   import * as chatService from '../services/chatService'

   On component mount (useEffect):
     Call chatService.createSession()
     Store returned sessionId in state

   On send message:
     Call chatService.sendMessage(sessionId, content,
                                  inputMode, language)
     Handle the response to update messages state

   On save case log button click:
     If isAuthenticated:
       Call chatService.saveSession(sessionId)
       Show success feedback
     Else:
       Show prompt: "কেস লগ সেভ করতে লগইন করুন"
       Navigate to /login

   On PDF download button click:
     Call chatService.downloadPdf(sessionId)
     Trigger browser download:
       const url = URL.createObjectURL(blob)
       const a = document.createElement('a')
       a.href = url
       a.download = 'protiker-summary.pdf'
       a.click()
       URL.revokeObjectURL(url)

── LoginPage.jsx ──

1. Import useAuth:
   import { useAuth } from '../context/AuthContext'

2. Replace the mock login call:
   const { login } = useAuth()

3. In handleSubmit:
   Remove any mock setTimeout logic.
   Replace with:

   const result = await login(email, password)
   if (!result.success) {
     setApiError(result.message)
   }
   /* Navigation is handled inside AuthContext.login() */

4. "লগইন ছাড়া চালিয়ে যান" button:
   import { useAuth } from '../context/AuthContext'
   const { continueAnonymously } = useAuth()
   On click: continueAnonymously()

── SignupPage.jsx ──

1. Import useAuth:
   import { useAuth } from '../context/AuthContext'

2. Replace the mock signup call:
   const { signup } = useAuth()

3. In handleSubmit:
   Remove mock logic. Replace with:

   const result = await signup({
     name             : formData.name,
     email            : formData.email,
     password         : formData.password,
     phone            : formData.phone || null,
     role             : selectedRole,
     preferredLanguage: formData.preferredLanguage,
     division         : formData.division || null
     /* sessionToken is added automatically
        inside authService.signup() */
   })

   if (!result.success) {
     setApiError(result.message)
   }
   /* Navigation handled inside AuthContext.signup() */

4. "লগইন ছাড়া চালিয়ে যান" button:
   const { continueAnonymously } = useAuth()
   On click: continueAnonymously()

── DashboardPage.jsx ──

1. Import useAuth:
   const { user, logout } = useAuth()

2. Replace any hardcoded mockUser with real user:
   Display user.name, user.role, user.division, etc.

3. Sidebar logout menu item:
   On click: logout()

4. Any navigation to /documents must use:
   import { useNavigate } from 'react-router-dom'
   const navigate = useNavigate()
   navigate('/documents')

── Sidebar.jsx ──

1. Import useAuth and useLocation:
   const { user, logout } = useAuth()
   const location = useLocation()

2. Determine active nav item from location.pathname:
   const isActive = (path) =>
     location.pathname.startsWith(path)

3. Show user name and role from useAuth in user card.

4. Logout nav item: call logout() on click.

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
ENVIRONMENT VARIABLE
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Create .env in the project root (if not exists):

  REACT_APP_API_URL=http://localhost:8080/api

Create .env.production for deployment:

  REACT_APP_API_URL=https://api.protiker.app/api

Never commit .env to git.
Add to .gitignore:
  .env
  .env.local
  .env.production

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
CORS — SPRING BOOT BACKEND CHECK
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Verify your Spring Boot SecurityConfig.java has:

  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(List.of(
      "http://localhost:3000",
      "https://protiker.app"
    ));
    config.setAllowedMethods(List.of(
      "GET","POST","PUT","PATCH","DELETE","OPTIONS"
    ));
    config.setAllowedHeaders(List.of(
      "Authorization",
      "Content-Type",
      "X-Session-Token"
    ));
    config.setAllowCredentials(true);

    UrlBasedCorsConfigurationSource source =
      new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    return source;
  }

If X-Session-Token is not in allowedHeaders,
add it — the Axios interceptor sends it on
every request.

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
COMPLETE FLOW DIAGRAM (for reference)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

App starts
  ↓
AuthProvider mounts
  ↓
Check localStorage for JWT
  ├── No JWT → dispatch AUTH_FAILURE
  │            isLoading: false
  │            User is anonymous
  │
  └── JWT found → call GET /api/auth/me
        ├── 200 OK → dispatch AUTH_SUCCESS
        │            isLoading: false
        │            User is authenticated
        │
        └── 401 → clearAuth()
                   dispatch AUTH_FAILURE
                   isLoading: false
                   User is anonymous
  ↓
Routes render
  ├── "/" → Navigate to "/chat"
  │
  ├── "/chat" → ChatPage
  │    ├── Anonymous: show "লগইন করুন" button
  │    └── Authenticated: show user avatar + name
  │
  ├── "/login" → PublicRoute → LoginPage
  │    └── If already auth: redirect to /chat
  │
  ├── "/signup" → PublicRoute → SignupPage
  │    └── If already auth: redirect to /chat
  │
  ├── "/dashboard" → ProtectedRoute → DashboardPage
  │    └── If not auth: save path, go to /login
  │
  └── "/documents/*" → ProtectedRoute → ...
       └── If not auth: save path, go to /login

User logs in via LoginPage:
  → AuthContext.login() called
  → Backend returns JWT + user
  → storage.saveAuth(jwt, user)
  → dispatch AUTH_SUCCESS
  → storage.consumeIntendedPath()
  → navigate(intendedPath || '/chat')

User logs out via Sidebar or ChatPage:
  → AuthContext.logout() called
  → storage.clearAuth() (session_token KEPT)
  → dispatch LOGOUT
  → navigate('/chat')
  → ChatPage shows "লগইন করুন" again

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FINAL REQUIREMENTS — NON-NEGOTIABLE
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

1.  Do NOT rebuild any existing page from scratch.
    Only add the minimum wiring code needed.

2.  AuthProvider MUST be inside BrowserRouter
    in App.jsx — not wrapping it from outside.
    (Because AuthContext uses useNavigate.)

3.  The loading screen must show while isLoading
    is true — before any route renders. This
    prevents a flash of the wrong page.

4.  Anonymous users MUST be able to use /chat
    fully without logging in. The chat API calls
    (createSession, sendMessage) must work with
    just X-Session-Token header — no JWT needed.

5.  session_token must NEVER be deleted on logout.
    Only JWT and user are cleared. This preserves
    the anonymous user's chat history linkage.

6.  After login: go to consumeIntendedPath().
    After signup: always go to /chat.
    After logout: always go to /chat.

7.  The "লগইন করুন" button in ChatPage TopBar
    must be visible and working for anonymous users.

8.  The user avatar, name, and logout option in
    ChatPage TopBar must be visible for auth users.

9.  All API calls must go through src/services/api.js
    — never use raw axios anywhere else in the project.

10. The .env file must exist with REACT_APP_API_URL.
    No hardcoded localhost URLs inside components.

11. If the backend returns the user object nested
    inside response.data.data (double-wrapped),
    unwrap correctly in authService.js:
    const user = response?.data?.data
               || response?.data
               || response

12. CORS must allow the X-Session-Token header.
    Verify this in Spring Boot before testing.
```

---

## What This Prompt Does — Summary

```
Creates 5 new files:
  storage.js          — all localStorage in one place
  api.js              — Axios with interceptors
  authService.js      — login / signup / me calls
  chatService.js      — session / message / pdf calls
  AuthContext.jsx     — global auth state + actions
  ProtectedRoute.jsx  — redirects anonymous to /login
  PublicRoute.jsx     — redirects auth users to /chat
  GlobalErrorToast.jsx— shows server errors in Bengali
  App.jsx             — all routes wired correctly

Modifies 5 existing files minimally:
  ChatPage.jsx    — add login button / user avatar
  LoginPage.jsx   — replace mock with real auth
  SignupPage.jsx  — replace mock with real auth
  DashboardPage.jsx — use real user from AuthContext
  Sidebar.jsx     — active route + real logout
```