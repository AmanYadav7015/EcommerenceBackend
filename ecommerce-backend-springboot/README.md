# Ecommerce Backend (Spring Boot + MongoDB + JWT)

This project matches the **PRD requirements**: REST APIs, JWT auth, validation, global exception handling, Swagger, pagination/sorting/filtering, caching, file upload, rate limiting, analytics endpoints.

## 1) Run MongoDB
### Local MongoDB
- Start MongoDB service
- Default DB: `ecommerce_db`

### OR MongoDB Atlas
Set env:
- `MONGODB_URI=mongodb+srv://...`

## 2) Run Backend
```bash
mvn clean install
mvn spring-boot:run
```

Server: `http://localhost:8080`

Swagger UI: `http://localhost:8080/swagger`

## 3) Default Roles
- `ROLE_USER`
- `ROLE_ADMIN`

## 4) Main APIs
### Auth
- `POST /api/auth/register`
- `POST /api/auth/login`

### Products (Admin for create/update/delete)
- `POST /api/products`
- `PUT /api/products/{id}`
- `DELETE /api/products/{id}`
- `GET /api/products/{id}`
- `GET /api/products?page=0&size=10&sortBy=createdAt&direction=DESC&minPrice=0&maxPrice=999999&search=laptop`

### Cart
- `POST /api/cart/add`
- `POST /api/cart/remove`
- `GET /api/cart/me`

### Orders
- `POST /api/orders/checkout`
- `GET /api/orders/me`
- `GET /api/orders/{id}`

### File Upload (Admin)
- `POST /api/files/upload` (multipart `file`)

### Analytics (Admin)
- `GET /api/analytics/sales`
- `GET /api/analytics/top-products?limit=5`

## 5) Rate Limiting
Simple Bucket4j filter:
- 60 requests / minute per IP

## 6) Notes for Viva
Be ready to explain:
- JWT flow
- SecurityConfig + filter chain
- DTO validation
- Repository queries
- Pagination + sorting
- Global exception handler
- File upload flow
- Cache usage
