import z from "zod";

export const UserSchema = z.object({
    email: z.string(),
    firstName: z.string(),
    lastName: z.string()
})

export type User = z.infer<typeof UserSchema>;