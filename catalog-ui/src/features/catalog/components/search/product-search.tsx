import Search from '@mui/icons-material/Search'
import { Alert, InputAdornment, TextField } from '@mui/material'
import { DataGrid, type GridPaginationModel } from '@mui/x-data-grid';
import { useEffect, useState } from 'react'
import type { Product } from '../../product';
import { useDebounce } from '../../../../hooks/use-debounce';
import { productGridColumns } from './product-grid-columns';
import { searchProducts } from '../../../../api/product';

const CatalogSearch = () => {
    const [query, setQuery] = useState("");
    const debouncedQuery = useDebounce(query, 500);
    const [paginationModel, setPaginationModel] = useState<GridPaginationModel>({
        page: 0,
        pageSize: 10,
    });
    const [searchResult, setSearchResult] = useState<{
        query: string;
        page: number;
        pageSize: number;
        products: Product[];
        total: number;
        error?: string;
    } | null>(null);
    const { page, pageSize } = paginationModel;

    useEffect(() => {
        if (debouncedQuery.length < 3) return;

        const controller = new AbortController();

        searchProducts(debouncedQuery, controller.signal, page, pageSize)
            .then(({ items, total }) => {
                if (!controller.signal.aborted) {
                    setSearchResult({
                        query: debouncedQuery,
                        page,
                        pageSize,
                        products: items,
                        total,
                    });
                }
            })
            .catch((searchError: unknown) => {
                if (controller.signal.aborted) return;
                setSearchResult({
                    query: debouncedQuery,
                    page,
                    pageSize,
                    products: [],
                    total: 0,
                    error: searchError instanceof Error ? searchError.message : 'Unable to search products.',
                });
            });

        return () => controller.abort();
    }, [debouncedQuery, page, pageSize]);

    const result = searchResult?.query === debouncedQuery
        && searchResult.page === page
        && searchResult.pageSize === pageSize
        ? searchResult
        : null;
    return (
        <>
            <TextField
                label="Search Products"
                slotProps={{
                    input: {
                        endAdornment: (
                            <InputAdornment position="end">
                                <Search />
                            </InputAdornment>
                        ),
                    },
                }}
                placeholder="Search..."
                sx={{ width: "75%" }}
                onChange={(e) => {
                    setQuery(e.target.value);
                    setPaginationModel((current) => current.page === 0
                        ? current
                        : { ...current, page: 0 });
                }}
            />
            {result?.error && <Alert severity="error">{result.error}</Alert>}
            <DataGrid
                rows={result?.products ?? []}
                columns={productGridColumns}
                paginationMode="server"
                rowCount={searchResult?.query === debouncedQuery ? searchResult.total : 0}
                paginationModel={paginationModel}
                onPaginationModelChange={setPaginationModel}
                pageSizeOptions={[5, 10, 25]}
                loading={debouncedQuery.length >= 3 && result === null}
            />
        </>
    )
}

export default CatalogSearch