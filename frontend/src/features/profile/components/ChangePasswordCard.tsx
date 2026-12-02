import { useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { Eye, EyeOff } from "lucide-react";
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
import { getApiErrorMessage } from "@/lib/apiError";
import { changePasswordSchema, type ChangePasswordFormValues } from "../schemas/profile.schemas";
import { useChangePassword } from "../hooks/useProfile";

interface ChangePasswordCardProps {
    email: string;
}


export function ChangePasswordCard( { email }: ChangePasswordCardProps) {
    const [showPasswords, setShowPasswords] = useState(false);
    const { mutate, isPending, error, reset: resetMutation } = useChangePassword();

    const {
        register,
        handleSubmit,
        reset,
        formState: { errors },
    } = useForm<ChangePasswordFormValues>({
        resolver: zodResolver(changePasswordSchema),
        defaultValues: {
            currentPassword: "",
            newPassword: "",
            confirmPassword: "",
        },
    });

    const onSubmit = ({ currentPassword, newPassword }: ChangePasswordFormValues) => {
        resetMutation();
        mutate(
            { currentPassword, newPassword },
            { onSuccess: () => reset() }
        );
    };

    const inputType = showPasswords ? "text" : "password";

    return (
        <form onSubmit={handleSubmit(onSubmit)}>
            <input
                type="text"
                name="username"
                autoComplete="username"
                value={email}
                readOnly
                hidden
            />
            <Card>
                <CardHeader>
                    <CardTitle>Change Password</CardTitle>
                    <CardDescription>
                        Choose a strong password you don&apos;t use elsewhere.
                    </CardDescription>
                    <CardAction>
                        <Button
                            type="button"
                            variant="outline"
                            size="sm"
                            className="gap-1.5"
                            onClick={() => setShowPasswords((prev) => !prev)}
                        >
                            {showPasswords ? (
                                <>
                                    <EyeOff className="h-3.5 w-3.5" />
                                    Hide
                                </>
                            ) : (
                                <>
                                    <Eye className="h-3.5 w-3.5" />
                                    Show
                                </>
                            )}
                        </Button>
                    </CardAction>
                </CardHeader>

                <CardContent className="space-y-4">
                    {error && (
                        <div className="rounded-md border border-destructive/30 bg-destructive/10 px-3 py-2 text-sm text-destructive">
                            {getApiErrorMessage(error, "Failed to update password.")}
                        </div>
                    )}

                    <div className="space-y-2">
                        <Label htmlFor="currentPassword">Current Password</Label>
                        <Input
                            id="currentPassword"
                            type={inputType}
                            autoComplete="current-password"
                            {...register("currentPassword")}
                        />
                        {errors.currentPassword && (
                            <p className="text-xs text-destructive">
                                {errors.currentPassword.message}
                            </p>
                        )}
                    </div>

                    <div className="grid gap-4 sm:grid-cols-2">
                        <div className="space-y-2">
                            <Label htmlFor="newPassword">New Password</Label>
                            <Input
                                id="newPassword"
                                type={inputType}
                                autoComplete="new-password"
                                {...register("newPassword")}
                            />
                            {errors.newPassword && (
                                <p className="text-xs text-destructive">
                                    {errors.newPassword.message}
                                </p>
                            )}
                        </div>

                        <div className="space-y-2">
                            <Label htmlFor="confirmPassword">Confirm New Password</Label>
                            <Input
                                id="confirmPassword"
                                type={inputType}
                                autoComplete="new-password"
                                {...register("confirmPassword")}
                            />
                            {errors.confirmPassword && (
                                <p className="text-xs text-destructive">
                                    {errors.confirmPassword.message}
                                </p>
                            )}
                        </div>
                    </div>
                </CardContent>

                <CardFooter className="justify-between border-t">
                    <p className="text-xs text-muted-foreground">
                        Must be at least 8 characters.
                    </p>
                    <Button type="submit" disabled={isPending}>
                        {isPending ? "Updating..." : "Update Password"}
                    </Button>
                </CardFooter>
            </Card>
        </form>
    );
}