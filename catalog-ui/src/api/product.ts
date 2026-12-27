import type { Product } from "../features/catalog/product";

export interface ProductSearchResponse {
	items: Product[];
	page: number;
	size: number;
	total: number;
	totalPages: number;
}

export async function searchProducts(
	query: string,
	signal: AbortSignal,
	page: number,
	size: number,
): Promise<ProductSearchResponse> {
	const baseUrl = (import.meta.env.VITE_API_BASE_URL || "/api").replace(/\/+$/, "");
	const params = new URLSearchParams({
		q: query.trim(),
		page: String(page),
		size: String(size),
	});
	const response = await fetch(`${baseUrl}/products/search?${params.toString()}`, { signal });

	if (!response.ok) {
		throw new Error(`Product search failed: ${response.status} ${response.statusText}`);
	}

	return (await response.json()) as ProductSearchResponse;
}

