
import {z} from 'zod'

export const LoginDataSchema = z.object({
  email: z.string(),
  password: z.string()
})

export const RegisterDataSchema = z.object({
  email: z.string().nullable(),
  password: z.string().nullable(),
  firstName: z.string().nullable(),
  lastName: z.string().nullable(),
})

export const UserDataSchema = z.object({
  email: z.string(),
  firstName: z.string(),
  lastName: z.string(),
})

export const ChangePasswordSchema =  z.object({
  currPassword: z.string(),
  newPassword: z.string(),
})

export type LoginData = z.infer<typeof LoginDataSchema>
export type RegisterData = z.infer<typeof RegisterDataSchema>
export type UserData = z.infer<typeof UserDataSchema>
export type ChangePasswordRequest = z.infer<typeof ChangePasswordSchema>