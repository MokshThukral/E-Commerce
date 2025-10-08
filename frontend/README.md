# ECommerce Frontend (React + Vite)

This is the React frontend for the Spring Boot ECommerce application.

## Features Implemented

### Authentication
- **Login/Register**: Users can create accounts and login
- **Role-based Access**: Different UI for ADMIN vs CUSTOMER users
- **Profile Management**: Users can update their profile information

### Product Management
- **Product Listing**: View all products with search functionality
- **Admin Features**: Add, edit, delete products (Admin only)
- **Admin Access Control**: Shows "Admin login required" for non-admin users

### User Interface
- **Responsive Design**: Works on desktop and mobile devices
- **Modern UI**: Clean, professional design with hover effects
- **Navigation**: Header with role-based navigation links
- **Error Handling**: User-friendly error messages

## Setup Instructions

### Prerequisites
- Node.js 20+ (due to Vite requirements)
- npm or yarn
- Spring Boot backend running on port 8080

### Installation

1. Navigate to frontend directory:
```bash
cd frontend
```

2. Install dependencies:
```bash
npm install
```

3. Start the development server:
```bash
npm run dev
```

The frontend will be available at: http://localhost:5173

## API Integration

The frontend communicates with the Spring Boot backend at `http://localhost:8080/api`

### Implemented API Endpoints:
- `POST /api/users/login` - User authentication
- `POST /api/users/register` - User registration  
- `PUT /api/users/{id}` - Update user profile
- `GET /api/products` - Get all products
- `GET /api/products/search` - Search products
- `DELETE /api/products/{id}` - Delete product (Admin only)

## Role-Based Features

### For All Users:
- View products
- Search products
- Register/Login

### For Customers:
- View profile
- Update profile
- View orders (placeholder)

### For Admins:
- All customer features
- Add/Edit/Delete products
- Admin dashboard
- User management (placeholder)
- Order management (placeholder)

## Running with Backend

1. Start Spring Boot backend:
```bash
cd ..
mvn spring-boot:run
```

2. Start React frontend (in separate terminal):
```bash
cd frontend
npm run dev
```

3. Access the application:
- Frontend: http://localhost:5173
- Backend API: http://localhost:8080/api

## React Compiler

The React Compiler is not enabled on this template because of its impact on dev & build performances. To add it, see [this documentation](https://react.dev/learn/react-compiler/installation).

## Expanding the ESLint configuration

If you are developing a production application, we recommend using TypeScript with type-aware lint rules enabled. Check out the [TS template](https://github.com/vitejs/vite/tree/main/packages/create-vite/template-react-ts) for information on how to integrate TypeScript and [`typescript-eslint`](https://typescript-eslint.io) in your project.
