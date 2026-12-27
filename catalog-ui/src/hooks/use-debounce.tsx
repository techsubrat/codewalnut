import { useEffect, useState } from "react";

export function useDebounce(value: string, delay: number): string {
	const [debouncedValue, setDebouncedValue] = useState(value);

	useEffect(() => {
        const trimmedQuery = value.trim();
		const timer = window.setTimeout(() => {
			setDebouncedValue(trimmedQuery);
		}, delay);

		return () => window.clearTimeout(timer);
	}, [value, delay]);

	return debouncedValue;
}
