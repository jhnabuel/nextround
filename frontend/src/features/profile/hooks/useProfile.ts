import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useNavigate } from "react-router-dom";
import { toast } from "sonner";
import { profileService } from "../../../services/profile.service";
import { profileKeys } from "../api/profileKeys";
import type {
    ChangePasswordRequest,
    DeleteAccountRequest,
    UpdateProfileRequest,
} from "../types/profile.types";
import { useAuthStore } from "../../../store/useAuthStore";


export function useProfile(){
    return useQuery({
        queryKey: profileKeys.me(),
        queryFn: () => profileService.getUserProfile(),
        staleTime: 5 * 60 * 1000,
    });
}

export function useUpdateProfile(){
    const queryClient = useQueryClient();
    const updateUser = useAuthStore((s) => s.updateUser);

    return useMutation({
        mutationFn: (payload: UpdateProfileRequest) => profileService.updateProfile(payload),
        onSuccess: (updatedProfile) => {
            queryClient.setQueryData(profileKeys.me(), updatedProfile);
            updateUser({
                firstName: updatedProfile.firstName,
                lastName: updatedProfile.lastName,
            });
            toast.success("Profile updated");
        },
    });
}

export function useChangePassword() {
    return useMutation({
        mutationFn: (payload: ChangePasswordRequest) =>
            profileService.changePassword(payload),
        onSuccess: () => {
            toast.success("Password updated");
        },
    });
}

export function useDeleteAccount() {
    const queryClient = useQueryClient();
    const navigate = useNavigate();
    const logout = useAuthStore((s) => s.logout);

    return useMutation({
        mutationFn: (payload: DeleteAccountRequest) =>
            profileService.deleteAccount(payload),
        onSuccess: () => {
            // Wipe ALL cached queries so the next user on this browser sees zero stale data
            queryClient.clear();
            logout();
            toast.success("Account deleted");
            navigate("/login", { replace: true });
        },
    });
}