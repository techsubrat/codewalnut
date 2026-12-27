# Run Instruction

Clone the public repository:
```sh
git clone https://github.com/techsubrat/codewalnut.git
cd codewalnut-catalog-greenfield
git checkout feature/product-search
docker compose up --build
```

Load the data to mongodb and create indexes by using seed.js inside data directory

Product Search can be done with two parameters q (for product name or namekey search) and category for word search by product category along with pagination parameters.

Created 2 indexes in mongosh. one with 3 fields active, category and nameKey and another with active, and category fields with text search

In catalog-ui, implemented material-ui for frontend designing. Used debounce search with a delay of 500-millisecond delay.

Output can be verified in the frontend using URL - http://localhost:5173/ or with swagger UI - http://localhost:8082/swagger-ui/index.html?continue#/catalog-controller/search

Used AbortController in UI for cancelling previous API request while searching.
