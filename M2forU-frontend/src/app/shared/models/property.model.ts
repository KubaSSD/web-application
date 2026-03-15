import z from 'zod';

export const AddressSchema = z.object({
  city: z.string().nullable(),
  street: z.string().nullable(),
  zipCode: z.string().nullable(),
  houseNumber: z.string().nullable(),
});

export const PropertySchema = z.object({
  id: z.int().optional(),
  title: z.string().nullable(),
  description: z.string().nullable(),
  price: z.float32().nullable(),
  area: z.float32().nullable(),
  roomCount: z.int().nullable(),
  address: AddressSchema,
  ownerEmail: z.string().nullable().optional(),
  tenantEmail: z.string().nullable().optional(),
  promoted: z.boolean(),
  active: z.boolean(),
  favorite: z.boolean().optional(),
  propertyGroupId: z.number().optional(),
  averageRating: z.number().optional(),
  mainImageUrl: z.string().optional(),
});

export type Property = z.infer<typeof PropertySchema>;
