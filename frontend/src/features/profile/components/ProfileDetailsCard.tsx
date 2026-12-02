import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from "@/components/ui/card";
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
        <Card>
            <CardHeader className="flex flex-row items-start justify-between gap-4">
                <div>
                    <CardTitle>Profile Details</CardTitle>
                    <CardDescription>Update your personal information.</CardDescription>
                </div>
                <Badge variant="secondary">{profile.role}</Badge>
            </CardHeader>

            <form onSubmit={handleSubmit(onSubmit)}>
                <CardContent className="space-y-4">
                    {error && (
                        <p className="text-sm text-destructive">
                            {getApiErrorMessage(error, "Failed to update profile.")}
                        </p>
                    )}

                    <div className="space-y-2">
                        <Label htmlFor="email">Email</Label>
                        <Input id="email" value={profile.email} disabled className="bg-muted" />
                    </div>

                    <div className="grid gap-4 sm:grid-cols-2">
                        <div className="space-y-2">
                            <Label htmlFor="firstName">First Name</Label>
                            <Input id="firstName" {...register("firstName")} />
                            {errors.firstName && (
                                <p className="text-sm text-destructive">{errors.firstName.message}</p>
                            )}
                        </div>

                        <div className="space-y-2">
                            <Label htmlFor="lastName">Last Name</Label>
                            <Input id="lastName" {...register("lastName")} />
                            {errors.lastName && (
                                <p className="text-sm text-destructive">{errors.lastName.message}</p>
                            )}
                        </div>
                    </div>
                </CardContent>

                <CardFooter className="border-t pt-4">
                    <Button type="submit" disabled={!isDirty || isPending}>
                        {isPending ? "Saving..." : "Save Changes"}
                    </Button>
                </CardFooter>
            </form>
        </Card>
    );
}