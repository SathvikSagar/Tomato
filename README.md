# 🍅 Tomato Live — Real-Time Food Ordering & Delivery Platform

Tomato Live is a food ordering and delivery platform designed to streamline the complete order lifecycle — from customer checkout to restaurant preparation, rider assignment, pickup, and final delivery.

The platform uses **Spring Boot, React, PostgreSQL, and Redis** to support order management, restaurant operations, rider dispatch, and real-time delivery tracking.

## 🚀 Key Features

### 👤 Customer
- User registration and authentication.
- Browse restaurants and menus.
- Add items to cart and place orders.
- Mock payment integration.
- Track order status and delivery progress.
- Customer support interface.

### 🍽️ Restaurant
- Restaurant dashboard.
- Receive and manage incoming orders.
- Accept or reject orders.
- Update preparation and order-ready status.
- Manage order fulfillment.

### 🛵 Rider
- Rider registration and approval workflow.
- Rider availability management.
- Location updates.
- Nearby rider discovery and dispatch.
- Accept delivery assignments.
- Update pickup and delivery status.

### 🛡️ Admin
- Admin dashboard.
- Manage users, restaurants, and riders.
- Review pending restaurant and rider registrations.
- Approve or reject applications.
- Monitor platform operations.

### ⚡ Real-Time & Backend Capabilities
- Redis-based geospatial rider location tracking.
- Proximity-based rider dispatch.
- Real-time order status updates.
- JWT-based authentication and role-based authorization.
- Idempotency support for safer order processing.
- Payment verification and webhook handling.

## 🏗️ Tech Stack

| Layer | Technologies |
|---|---|
| Frontend | React.js, Vite, JavaScript |
| Backend | Java 21, Spring Boot |
| Database | PostgreSQL |
| Caching & Geospatial | Redis |
| Authentication | Spring Security, JWT |
| API | REST APIs |
| Deployment | Render, Vercel |
| Infrastructure | Docker |
| AI Integration | Google Gemini API |

## 🧩 System Architecture

```text
                 CUSTOMER / RESTAURANT / RIDER / ADMIN
                                |
                                v
                       React + Vite Frontend
                                |
                                v
                       Spring Boot REST API
                                |
               +----------------+----------------+
               |                |                |
               v                v                v
           PostgreSQL         Redis         Gemini API
               |                |
               v                v
         Persistent Data   Rider Location &
                           Dispatch
                                |
                                v
                     Order & Delivery Lifecycle
```

## 🔄 Order Lifecycle

1. Customer selects restaurant items and checks out.
2. The backend creates the order and processes mock payment.
3. Restaurant receives the order.
4. Restaurant accepts the order and prepares it.
5. Restaurant marks the order as ready.
6. The dispatch system identifies nearby available riders.
7. A rider accepts the delivery assignment.
8. Rider picks up the order and updates delivery status.
9. Customer tracks the order until successful delivery.

## 📁 Project Structure

```text
Tomato/
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       └── resources/
│   ├── pom.xml
│   └── Dockerfile
│
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── layouts/
│   │   ├── pages/
│   │   └── services/
│   ├── package.json
│   └── vite.config.js
│
└── README.md
```

*Adjust the folder structure above if your actual repository uses a different layout.*

## ⚙️ Local Setup

### Prerequisites
- Java 21
- Maven
- Node.js and npm
- Docker
- PostgreSQL
- Redis

### 1. Clone the repository

```bash
git clone https://github.com/SathvikSagar/Tomato.git
cd Tomato
```

### 2. Start PostgreSQL and Redis

Start your local PostgreSQL and Redis instances using Docker or your existing installations.

Ensure the database `tomato_live` exists.

### 3. Configure Backend

Configure your environment variables or local `application.yml` values:

```env
DB_URL=jdbc:postgresql://localhost:5432/tomato_live
DB_USERNAME=tomato
DB_PASSWORD=your_database_password

REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_SSL=false

JWT_SECRET=your_jwt_secret
PAYMENT_WEBHOOK_SECRET=your_webhook_secret
PAYMENT_TOKEN_SECRET=your_payment_token_secret

APP_ADMIN_NAME=Admin
APP_ADMIN_EMAIL=admin@example.com
APP_ADMIN_PASSWORD=your_admin_password

GEMINI_API_KEY=your_gemini_api_key
```

Do not commit real credentials or `.env` files.

### 4. Run Backend

```bash
mvn clean install
mvn spring-boot:run
```

Backend runs at:

`http://localhost:8081`

### 5. Run Frontend

Navigate to the frontend directory:

```bash
cd frontend
npm install
```

Create a `.env` file:

```env
VITE_API_URL=http://localhost:8081
```

Start the frontend:

```bash
npm run dev
```

Frontend runs at:

`http://localhost:5173`

## 🌐 Deployment

| Component | Hosting |
|---|---|
| Frontend | Vercel |
| Backend | Render |
| PostgreSQL | Render PostgreSQL |
| Redis | Upstash Redis |

Production credentials and configuration are managed through environment variables.

## 🔐 Security

- JWT-based authentication.
- Role-based access control.
- Password hashing.
- Protected API endpoints.
- Payment webhook verification.
- Environment-based secret management.

## 🎯 Project Goal

The goal of Tomato Live is to build a scalable food ordering and delivery backend that handles real-world challenges such as concurrent order processing, restaurant fulfillment, rider availability, location-based dispatch, and reliable delivery tracking.
 ## 🔑 Demo Account Access

The following accounts are available for evaluating the Tomato Live platform.

| Role | Email | Account Status |
|---|---|---|
| Admin | `admin@tomatolive.com` | Active (verify) |
| Customer | `customer2@test.com` | Active |
| Rider | `rider2@test.com` | Verify approval |
| Restaurant | `restaurant2@test.com` | Pending verification |

### Demo Workflow

1. Log in as a customer and place an order.
2. Log in as a restaurant and accept and prepare the order.
3. Log in as an admin to approve pending restaurant and rider accounts.
4. Log in as a rider, accept the delivery assignment, and update delivery progress.
5. Track the order through the customer dashboard.

**Demo credentials:** Passwords are provided separately for evaluation.

**Note:** Restaurant and rider access may require admin approval before they can perform their respective operations.

## 👨‍💻 Developer

**Sathvik Sagar**

GitHub: [@SathvikSagar](https://github.com/SathvikSagar)

---

*Tomato Live — From restaurant checkout to doorstep delivery.*
