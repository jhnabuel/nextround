import { z } from "zod";

export const updateProfileSchema = z.object({
    firstName: z.string().trim().min(1, "First name is required").max(50, "First name must be 50 characters or fewer"),
    lastName: z.string().trim().min(1, "Last name is required").max(50, "Last name must be 50 characters or fewer"),
});

export const changePasswordSchema = z.object({
    currentPassword: z.string().refine((val) => val.trim().length > 0, "Current password is required"),
    newPassword: z.string().min(8, "New password must be at least 8 characters.").refine((val) => val.trim().length > 0, "New password cannot be blank"),
    confirmPassword: z.string().min(1, "Please confirm your new password"),
}).refine((data) => data.newPassword !== data.currentPassword,{
    message: "New password must be different from current password",
    path: ["newPassword"],
}).refine((data) => data.confirmPassword === data.newPassword, {
    message: "Passwords do not match",
    path: ["confirmPassword"],
});

export const deleteAccountSchema = z.object({
    password: z
        .string()
        .refine((val) => val.trim().length > 0, "Password is required to confirm deletion"),
});

export type UpdateProfileFormValues = z.infer<typeof updateProfileSchema>;
export type ChangePasswordFormValues = z.infer<typeof changePasswordSchema>;
export type DeleteAccountFormValues = z.infer<typeof deleteAccountSchema>;