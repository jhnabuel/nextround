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

interface DeleteAccountCardProps {
    email: string;
}

export function DeleteAccountCard( { email }: DeleteAccountCardProps) {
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
        <Card className="border-destructive/40">
            <CardHeader className="space-y-1">
                <CardTitle className="text-destructive">Danger Zone</CardTitle>
                <CardDescription>
                    Irreversible actions that permanently affect your account.
                </CardDescription>
            </CardHeader>

            <CardContent>
                <div className="flex flex-col gap-4 rounded-lg border border-destructive/20 bg-destructive/5 p-4 sm:flex-row sm:items-center sm:justify-between">
                    <div className="space-y-1">
                        <p className="text-sm font-medium">Delete Account</p>
                        <p className="text-xs text-muted-foreground">
                            Permanently remove your account, saved companies, and job applications.
                        </p>
                    </div>

                    <AlertDialog open={open} onOpenChange={handleOpenChange}>
                        <AlertDialogTrigger
                            render={<Button variant="destructive" className="shrink-0" />}
                        >
                            Delete Account
                        </AlertDialogTrigger>

                        <AlertDialogContent>
                            <AlertDialogHeader>
                                <AlertDialogTitle>Delete your account?</AlertDialogTitle>
                                <AlertDialogDescription>
                                    Enter your current password to permanently erase your account and
                                    all linked data. This cannot be undone.
                                </AlertDialogDescription>
                            </AlertDialogHeader>

                            <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
                                <input
                                    type="text"
                                    name="username"
                                    autoComplete="username"
                                    value={email}
                                    readOnly
                                    hidden
                                />

                                {error && (
                                    <div className="rounded-md border border-destructive/30 bg-destructive/10 px-3 py-2 text-sm text-destructive">
                                        {getApiErrorMessage(error, "Incorrect password.")}
                                    </div>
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
                                        <p className="text-xs text-destructive">
                                            {errors.password.message}
                                        </p>
                                    )}
                                </div>

                                <AlertDialogFooter>
                                    <AlertDialogCancel disabled={isPending}>
                                        Cancel
                                    </AlertDialogCancel>
                                    <Button
                                        type="submit"
                                        variant="destructive"
                                        disabled={isPending}
                                    >
                                        {isPending ? "Deleting..." : "Confirm Deletion"}
                                    </Button>
                                </AlertDialogFooter>
                            </form>
                        </AlertDialogContent>
                    </AlertDialog>
                </div>
            </CardContent>
        </Card>
    );
}