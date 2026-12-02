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
            <div className="mx-auto max-w-2xl space-y-6 p-6">
                <Skeleton className="h-8 w-48" />
                <Skeleton className="h-64 w-full" />
                <Skeleton className="h-72 w-full" />
                <Skeleton className="h-40 w-full" />
            </div>
        );
    }

    if (isError || !profile) {
        return (
            <div className="mx-auto max-w-2xl space-y-4 p-6">
                <p className="text-sm text-destructive">Failed to load profile.</p>
                <Button variant="outline" onClick={() => refetch()}>
                    Retry
                </Button>
            </div>
        );
    }

    return (
        <div className="mx-auto max-w-2xl space-y-6 p-6">
            <div>
                <h1 className="text-2xl font-semibold tracking-tight">Account Settings</h1>
                <p className="text-sm text-muted-foreground">
                    Manage your profile information, security, and account status.
                </p>
            </div>

            <ProfileDetailsCard profile={profile} />
            <ChangePasswordCard />
            <DeleteAccountCard />
        </div>
    );
}