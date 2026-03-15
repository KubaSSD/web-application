import z from 'zod';

export const ChartDataSchema = z.object({
  data: z.array(z.number()),
  label: z.string(),
  backgroundColor: z.string(),
  stack: z.string(),
});

export const DocumentDataSchema = z.object({
  id: z.number(),
  name: z.string(),
  url: z.string(),
  uploadDate: z.date(),
});

export const InvitationDataSchema = z.object({
  id: z.number(),
  firstName: z.string(),
  lastName: z.string(),
  phoneNumber: z.string(),
  sentAt: z.date(),
});

export const PhotoDataSchema = z.object({
  id: z.number(),
  url: z.string(),
  main: z.boolean(),
});

export const GroupDataSchema = z.object({
  id: z.number().optional(),
  name: z.string(),
  description: z.string(),
});

export type ChartData = z.infer<typeof ChartDataSchema>;
export type DocumentData = z.infer<typeof DocumentDataSchema>;
export type InvitationData = z.infer<typeof InvitationDataSchema>;
export type PhotoData = z.infer<typeof PhotoDataSchema>;
export type GroupData = z.infer<typeof GroupDataSchema>;
