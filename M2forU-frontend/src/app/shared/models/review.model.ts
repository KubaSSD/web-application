import z from "zod";


export const ReviewSchema = z.object({
    rating: z.int(),
    comment: z.string(),
    createdAt: z.coerce.date().optional()
});

export type Review = z.infer<typeof ReviewSchema>;