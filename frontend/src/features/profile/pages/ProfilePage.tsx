import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { useProfile } from "../hooks/useProfile";
import { ProfileDetailsCard } from "../components/ProfileDetailsCard";
import { ChangePasswordCard } from "../components/ChangePasswordCard";
import { DeleteAccountCard } from "../components/DeleteAccountCard";

export default function ProfilePage() {
    const { data: profile, isLoading, isError, refetch } = useProfile();

    if (isLoading) {
        return (
            <div className="mx-auto w-full max-w-3xl space-y-6 px-4 py-8 sm:px-6">
                <div className="space-y-2 border-b pb-5">
                    <Skeleton className="h-7 w-48" />
                    <Skeleton className="h-4 w-80" />
                </div>
                <Skeleton className="h-64 w-full rounded-xl" />
                <Skeleton className="h-64 w-full rounded-xl" />
                <Skeleton className="h-40 w-full rounded-xl" />
            </div>
        );
    }

    if (isError || !profile) {
        return (
            <div className="mx-auto w-full max-w-3xl px-4 py-8 sm:px-6">
                <div className="flex flex-col items-start gap-3 rounded-xl border border-destructive/30 bg-destructive/5 p-6">
                    <p className="text-sm font-medium text-destructive">
                        Failed to load your profile.
                    </p>
                    <Button variant="outline" size="sm" onClick={() => refetch()}>
                        Try Again
                    </Button>
                </div>
            </div>
        );
    }

    return (
        <div className="mx-auto w-full max-w-3xl space-y-6 px-4 py-8 sm:px-6">
            <div className="space-y-1 border-b pb-5">
                <h1 className="text-2xl font-semibold tracking-tight">Account Settings</h1>
                <p className="text-sm text-muted-foreground">
                    Manage your profile details, password, and account status.
                </p>
            </div>

            <div className="space-y-6">
                <ProfileDetailsCard profile={profile} />
                <ChangePasswordCard email={profile.email}/>
                <DeleteAccountCard email={profile.email}/>
            </div>
        </div>
    );
}