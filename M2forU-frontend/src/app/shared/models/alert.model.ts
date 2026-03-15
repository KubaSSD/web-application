import z from "zod";

export const AlertStatusSchema = z.enum(["NEW", "IN_PROGRESS", "RESOLVED", "CANCELLED"]);

export const AlertSchema = z.object({
    id: z.number(),
    title: z.string(),
    description: z.string(),
    status: AlertStatusSchema,
    createdAt: z.coerce.date()
});

export const CreateAlertSchema = z.object({
    title: z.string(),
    description: z.string()
});

export type AlertStatus = z.infer<typeof AlertStatusSchema>;
export type Alert = z.infer<typeof AlertSchema>;
export type CreateAlertRequest = z.infer<typeof CreateAlertSchema>;