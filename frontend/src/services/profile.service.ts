import { apiClient } from "../lib/apiClient";
import type { UserProfileResponse,
    UserRole,
    UpdateProfileRequest,
    ChangePasswordRequest,
    DeleteAccountRequest} from "../features/profile/types/profiles.types";

const PROFILE_BASE_URL = "/users/me";

export const profileService = {
    async getUserProfile(): Promise<UserProfileResponse>{
        const { data } = await apiClient.get<UserProfileResponse>(PROFILE_BASE_URL);
        return data;
    },

    async updateProfile(payload: UpdateProfileRequest): Promise<UserProfileResponse> {
        const { data } = await api.patch<UserProfileResponse>(PROFILE_BASE_URL, payload);
        return data;
    },

    async changePassword(payload: ChangePasswordRequest): Promise<void> {
        await api.patch<void>(`${PROFILE_BASE_URL}/password`, payload);
    },

    async deleteAccount(payload: DeleteAccountRequest): Promise<void> {
        await api.delete<void>(PROFILE_BASE_URL, { data: payload });
    },
}

