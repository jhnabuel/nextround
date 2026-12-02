import { isAxiosError } from "axios";

interface SpringErrorBody {
    message?: string;
    errors?: string[];
}

export function getApiErrorMessage(error: unknown, fallback = "Something went wrong"): string {
    if (isAxiosError<SpringErrorBody>(error)) {
        const data = error.response?.data;
        if (data?.message) return data.message;
        if (data?.errors?.length) return data.errors[0];
    }
    return fallback;
}