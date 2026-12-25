import { zodResolver } from '@hookform/resolvers/zod'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { apiClient } from '../../api/client'
import { useAuthStore } from '../../store/authStore'
import { loginSchema, registerSchema, type LoginValues, type RegisterValues } from './authSchemas'

type AuthResponse = { accessToken: string; refreshToken: string; user: { id: number; email: string; fullName: string; roles: string[] } }

export default function AuthPage() {
  const [mode, setMode] = useState<'login' | 'register'>('login')
  const [serverError, setServerError] = useState('')
  const setSession = useAuthStore((state) => state.setSession)

  const loginForm = useForm<LoginValues>({ resolver: zodResolver(loginSchema) })
  const registerForm = useForm<RegisterValues>({ resolver: zodResolver(registerSchema) })

  async function login(values: LoginValues) {
    setServerError('')
    try {
      const { data } = await apiClient.post<AuthResponse>('/auth/login', values)
      setSession(data.accessToken, data.refreshToken, data.user)
    } catch (error: unknown) {
      setServerError(error instanceof Error ? error.message : 'Unable to sign in')
    }
  }

  async function register(values: RegisterValues) {
    setServerError('')
    try {
      const { data } = await apiClient.post<AuthResponse>('/auth/register', values)
      setSession(data.accessToken, data.refreshToken, data.user)
    } catch (error: unknown) {
      setServerError(error instanceof Error ? error.message : 'Unable to create account')
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-card">
        <div className="brand-mark">SP</div>
        <h1>{mode === 'login' ? 'Welcome back' : 'Create account'}</h1>
        {serverError && <div className="error-banner" role="alert">{serverError}</div>}
        {mode === 'login' ? (
          <form onSubmit={loginForm.handleSubmit(login)}>
            <label>Email<input type="email" {...loginForm.register('email')} /></label>
            <span className="field-error">{loginForm.formState.errors.email?.message}</span>
            <label>Password<input type="password" {...loginForm.register('password')} /></label>
            <span className="field-error">{loginForm.formState.errors.password?.message}</span>
            <button type="submit">Sign in</button>
          </form>
        ) : (
          <form onSubmit={registerForm.handleSubmit(register)}>
            <label>Full name<input {...registerForm.register('fullName')} /></label>
            <span className="field-error">{registerForm.formState.errors.fullName?.message}</span>
            <label>Email<input type="email" {...registerForm.register('email')} /></label>
            <span className="field-error">{registerForm.formState.errors.email?.message}</span>
            <label>Phone (optional)<input {...registerForm.register('phone')} /></label>
            <label>Password<input type="password" {...registerForm.register('password')} /></label>
            <span className="field-error">{registerForm.formState.errors.password?.message}</span>
            <button type="submit">Create account</button>
          </form>
        )}
        <button className="link-button" type="button" onClick={() => setMode(mode === 'login' ? 'register' : 'login')}>
          {mode === 'login' ? 'New customer? Create an account' : 'Already registered? Sign in'}
        </button>
      </section>
    </main>
  )
}
