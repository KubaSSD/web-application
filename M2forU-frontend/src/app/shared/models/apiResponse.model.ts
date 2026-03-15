import z from 'zod';
import { PropertySchema } from './property.model';
import { UserSchema } from './user.model';
import { PaymentSchema, PaymentWithIdSchema } from './payment.model';
import { ReviewSchema } from './review.model';
import { AlertSchema } from './alert.model';
import {
  DocumentDataSchema,
  GroupDataSchema,
  InvitationDataSchema,
  PhotoDataSchema,
} from './general.model';
import { CalendarEventSchema } from './calendar-events.model';

export const ApiResponseSchema = z.object({
  message: z.string(),
  errorCode: z.int(),
  status: z.any(),
});

export const LoginApiResponseSchema = ApiResponseSchema.extend({
  token: z.string(),
  user: UserSchema,
});

export const PropertiesApiResponseSchema = ApiResponseSchema.extend({
  properties: z.array(PropertySchema),
});

export const PropertyApiResponseSchema = ApiResponseSchema.extend({
  property: PropertySchema,
  ownerEmail: z.string(),
  tenantEmail: z.string(),
});

export const UserApiResponseSchema = ApiResponseSchema.extend({
  user: UserSchema,
});

export const PaymentApiResponseSchema = ApiResponseSchema.extend({
  payments: z.array(PaymentWithIdSchema),
  totalUnpaid: z.number(),
});

export const ReviewsApiResponseSchema = ApiResponseSchema.extend({
    review: z.array(ReviewSchema),
    averageRating: z.number(),
})

export const AlertsApiResponseSchema = ApiResponseSchema.extend({
  alerts: z.array(AlertSchema),
});

export const DocumentsApiResponseSchema = ApiResponseSchema.extend({
  documents: z.array(DocumentDataSchema),
});

export const CalendarEventsApiResponseSchema = ApiResponseSchema.extend({
  events: z.array(CalendarEventSchema),
});

export const InvitationsApiResponseSchema = ApiResponseSchema.extend({
  invitations: z.array(InvitationDataSchema),
});

export const PhotosApiResponseSchema = ApiResponseSchema.extend({
  images: z.array(PhotoDataSchema),
});

export const GroupsApiResponseSchema = ApiResponseSchema.extend({
  groups: z.array(GroupDataSchema),
});

export type ApiResponse = z.infer<typeof ApiResponseSchema>;
export type PropertiesApiResponse = z.infer<typeof PropertiesApiResponseSchema>;
export type PropertyApiResponse = z.infer<typeof PropertyApiResponseSchema>;
export type UserApiResponse = z.infer<typeof UserApiResponseSchema>;
export type PaymentApiResponse = z.infer<typeof PaymentApiResponseSchema>;
export type ReviewsApiResponse = z.infer<typeof ReviewsApiResponseSchema>;
export type AlertsApiResponse = z.infer<typeof AlertsApiResponseSchema>;
export type DocumentsApiResponse = z.infer<typeof DocumentsApiResponseSchema>;
export type EventsApiResponse = z.infer<typeof CalendarEventsApiResponseSchema>;
export type InvitationsApiResponse = z.infer<typeof InvitationsApiResponseSchema>;
export type PhotosApiResponse = z.infer<typeof PhotosApiResponseSchema>;
export type GroupsApiResponse = z.infer<typeof GroupsApiResponseSchema>;
