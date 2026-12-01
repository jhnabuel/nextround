import { apiClient } from "../lib/apiClient";
import type { UserProfileResponse,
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
        const { data } = await apiClient.patch<UserProfileResponse>(PROFILE_BASE_URL, payload);
        return data;
    },

    async changePassword(payload: ChangePasswordRequest): Promise<void> {
        await apiClient.patch<void>(`${PROFILE_BASE_URL}/password`, payload);
    },

    async deleteAccount(payload: DeleteAccountRequest): Promise<void> {
        await apiClient.delete<void>(PROFILE_BASE_URL, { data: payload });
    },
}

