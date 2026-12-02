export type UserRole = "USER" | "ADMIN";

export type UserProfileResponse = {
    id: string;
    email: string;
    firstName: string;
    lastName: string;
    role: UserRole;
    createdAt: string;
    updatedAt: string;
};

// Derived directly from UserProfileResponse so fields stay in sync
export type UpdateProfileRequest = Pick<UserProfileResponse, "firstName" | "lastName">;

export type ChangePasswordRequest = {
    currentPassword: string;
    newPassword: string;
};

export type DeleteAccountRequest = {
    password: string;
};
