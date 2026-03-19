# Myntra Clone (Java + MongoDB + React)

This workspace contains a starter implementation of a Myntra-style e-commerce application using:

- **Backend:** Java Spring Boot + Spring Data MongoDB + JWT authentication
- **Database:** MongoDB
- **Frontend:** React + Vite

> ⚠️ This is a scaffolded starter project; it implements core flows (auth, products, cart, orders) and provides a foundation to build out the full feature set (OTP login, social login, personalization, advanced search, etc.).

---

## 🚀 Getting Started

### 1) Start MongoDB

Run a local MongoDB instance (default URI: `mongodb://localhost:27017/ecommerce`).

Alternatively, set `MONGODB_URI` to point to your MongoDB server.

### 2) Run the backend

```bash
cd backend
mvn spring-boot:run
```

The backend will start on **http://localhost:8080**.

### 3) Run the frontend

```bash
cd frontend
npm install
npm run dev
```

The UI will start on **http://localhost:3000** and proxy API calls to the backend.

---

## 📌 Implemented Core Features

- ✅ Email/password signup & login (JWT)
- ✅ OTP-based login (demo mode; OTP is logged to backend console)
- ✅ Guest checkout (place order without creating an account)
- ✅ Wishlist + recently viewed products
- ✅ Profile management (name, DOB, gender)
- ✅ Multiple addresses (save, primary)
- ✅ Product catalog APIs (listing, search, categories)
- ✅ Cart with add/update/remove
- ✅ Order placement + order history

## 🧭 Next Steps (Recommended Enhancements)

- Add **OTP-based login** and **guest checkout** flows
- Implement **social login** (Google, Facebook, Apple)
- Add **wishlist**, **recently viewed**, and **recommendations**
- Build **search with autocomplete**, filters, and image search
- Add **payments** integration (UPI / cards / COD)
- Implement **order tracking** and **returns**
- Enable **data export** (GDPR) formats (JSON/CSV)

---

## 🔧 Configuration

Configuration is stored in `backend/src/main/resources/application.yml`.

- `spring.data.mongodb.uri` – MongoDB connection string
- `app.jwt.secret` – JWT signing secret (change in production)
- `app.jwt.expiration-ms` – Token expiry in milliseconds
