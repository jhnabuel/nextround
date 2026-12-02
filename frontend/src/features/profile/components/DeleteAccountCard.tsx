import { useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import {
    AlertDialog,
    AlertDialogCancel,
    AlertDialogContent,
    AlertDialogDescription,
    AlertDialogFooter,
    AlertDialogHeader,
    AlertDialogTitle,
    AlertDialogTrigger,
} from "@/components/ui/alert-dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Button } from "@/components/ui/button";
import { getApiErrorMessage } from "@/lib/apiError";
import { deleteAccountSchema, type DeleteAccountFormValues } from "../schemas/profile.schemas";
import { useDeleteAccount } from "../hooks/useProfile";

export function DeleteAccountCard() {
    const [open, setOpen] = useState(false);
    const { mutate, isPending, error, reset: resetMutation } = useDeleteAccount();

    const {
        register,
        handleSubmit,
        reset,
        formState: { errors },
    } = useForm<DeleteAccountFormValues>({
        resolver: zodResolver(deleteAccountSchema),
        defaultValues: { password: "" },
    });

    const handleOpenChange = (nextOpen: boolean) => {
        setOpen(nextOpen);
        if (!nextOpen) {
            reset();
            resetMutation();
        }
    };

    const onSubmit = (data: DeleteAccountFormValues) => {
        mutate(data);
    };

    return (
        <Card className="border-destructive/50">
            <CardHeader>
                <CardTitle className="text-destructive">Danger Zone</CardTitle>
                <CardDescription>
                    Permanently delete your account along with all saved companies and job applications. This action cannot be undone.
                </CardDescription>
            </CardHeader>

            <CardContent>
                <AlertDialog open={open} onOpenChange={handleOpenChange}>
                    <AlertDialogTrigger render={<Button variant="destructive" />}>
                        Delete Account
                    </AlertDialogTrigger>

                    <AlertDialogContent>
                        <AlertDialogHeader>
                            <AlertDialogTitle>Delete your account?</AlertDialogTitle>
                            <AlertDialogDescription>
                                Enter your current password to permanently erase your account and all linked data.
                            </AlertDialogDescription>
                        </AlertDialogHeader>

                        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
                            {error && (
                                <p className="text-sm text-destructive">
                                    {getApiErrorMessage(error, "Incorrect password.")}
                                </p>
                            )}

                            <div className="space-y-2">
                                <Label htmlFor="deletePassword">Current Password</Label>
                                <Input
                                    id="deletePassword"
                                    type="password"
                                    autoComplete="current-password"
                                    {...register("password")}
                                />
                                {errors.password && (
                                    <p className="text-sm text-destructive">{errors.password.message}</p>
                                )}
                            </div>

                            <AlertDialogFooter>
                                <AlertDialogCancel disabled={isPending}>Cancel</AlertDialogCancel>
                                <Button type="submit" variant="destructive" disabled={isPending}>
                                    {isPending ? "Deleting..." : "Confirm Deletion"}
                                </Button>
                            </AlertDialogFooter>
                        </form>
                    </AlertDialogContent>
                </AlertDialog>
            </CardContent>
        </Card>
    );
}