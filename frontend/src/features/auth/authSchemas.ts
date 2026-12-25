import { z } from 'zod'

export const loginSchema = z.object({
  email: z.email('Enter a valid email'),
  password: z.string().min(1, 'Password is required'),
})

export const registerSchema = z.object({
  fullName: z.string().min(2, 'Full name is required').max(160),
  email: z.email('Enter a valid email'),
  phone: z.string().max(32).optional(),
  password: z.string().min(8, 'Password must be at least 8 characters').max(100),
})

export type LoginValues = z.infer<typeof loginSchema>
export type RegisterValues = z.infer<typeof registerSchema>
