/**
 * Reads the message of an error response. The backend always answers errors with {"message": "..."},
 * so the text can be shown to the user as it is. Falls back if the body has no message.
 */
export async function readErrorMessage(response: Response, fallback: string): Promise<string> {
    try {
        const body: unknown = await response.json();
        if (
            body !== null &&
            typeof body === 'object' &&
            'message' in body &&
            typeof body.message === 'string' &&
            body.message.trim() !== ''
        ) {
            return body.message;
        }
    } catch {
        // Not JSON, e.g. an HTML error page from a proxy
    }
    return fallback;
}