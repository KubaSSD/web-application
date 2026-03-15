import z from "zod";


export const PaymentSchema = z.object({
    id: z.number().optional(),
    amount: z.number(),
    date: z.date(),
    type: z.string(),
    paid: z.boolean().optional()
});

export type Payment = z.infer<typeof PaymentSchema>;

export const PaymentWithIdSchema = PaymentSchema.extend({
  id: z.number(),
  paid: z.boolean()
});

export type PaymentWithId = z.infer<typeof PaymentWithIdSchema>;