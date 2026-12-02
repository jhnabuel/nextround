import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import {
    Card,
    CardAction,
    CardContent,
    CardDescription,
    CardFooter,
    CardHeader,
    CardTitle,
} from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { getApiErrorMessage } from "@/lib/apiError";
import { updateProfileSchema, type UpdateProfileFormValues } from "../schemas/profile.schemas";
import type { UserProfileResponse } from "../types/profile.types";
import { useUpdateProfile } from "../hooks/useProfile";

interface ProfileDetailsCardProps {
    profile: UserProfileResponse;
}

export function ProfileDetailsCard({ profile }: ProfileDetailsCardProps) {
    const { mutate, isPending, error } = useUpdateProfile();

    const {
        register,
        handleSubmit,
        formState: { errors, isDirty },
    } = useForm<UpdateProfileFormValues>({
        resolver: zodResolver(updateProfileSchema),
        values: {
            firstName: profile.firstName,
            lastName: profile.lastName,
        },
    });

    const onSubmit = (data: UpdateProfileFormValues) => {
        mutate(data);
    };

    return (
        <form onSubmit={handleSubmit(onSubmit)}>
            <Card>
                <CardHeader>
                    <CardTitle>Profile Details</CardTitle>
                    <CardDescription>Update your personal information.</CardDescription>
                    <CardAction>
                        <Badge variant="secondary">{profile.role}</Badge>
                    </CardAction>
                </CardHeader>

                <CardContent className="space-y-4">
                    {error && (
                        <div className="rounded-md border border-destructive/30 bg-destructive/10 px-3 py-2 text-sm text-destructive">
                            {getApiErrorMessage(error, "Failed to update profile.")}
                        </div>
                    )}

                    <div className="space-y-2">
                        <Label htmlFor="email">Email</Label>
                        <Input
                            id="email"
                            value={profile.email}
                            disabled
                            className="bg-muted/60 text-muted-foreground"
                        />
                        <p className="text-xs text-muted-foreground">
                            Email address cannot be changed.
                        </p>
                    </div>

                    <div className="grid gap-4 sm:grid-cols-2">
                        <div className="space-y-2">
                            <Label htmlFor="firstName">First Name</Label>
                            <Input id="firstName" {...register("firstName")} />
                            {errors.firstName && (
                                <p className="text-xs text-destructive">{errors.firstName.message}</p>
                            )}
                        </div>

                        <div className="space-y-2">
                            <Label htmlFor="lastName">Last Name</Label>
                            <Input id="lastName" {...register("lastName")} />
                            {errors.lastName && (
                                <p className="text-xs text-destructive">{errors.lastName.message}</p>
                            )}
                        </div>
                    </div>
                </CardContent>

                <CardFooter className="justify-between border-t">
                    <p className="text-xs text-muted-foreground">
                        {isDirty ? "You have unsaved changes." : "All changes saved."}
                    </p>
                    <Button type="submit" disabled={!isDirty || isPending}>
                        {isPending ? "Saving..." : "Save Changes"}
                    </Button>
                </CardFooter>
            </Card>
        </form>
    );
}