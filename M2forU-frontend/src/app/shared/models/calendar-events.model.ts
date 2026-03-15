import { z } from "zod";

export const CalendarEventSchema = z.object({
  id: z.number().optional(),
  title: z.string(),
  description: z.string().optional(),
  eventDate: z.coerce.date()
});

export type CalendarEvent = z.infer<typeof CalendarEventSchema>;