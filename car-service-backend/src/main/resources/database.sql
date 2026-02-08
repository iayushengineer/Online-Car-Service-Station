-- Database Reference File
-- Unified Authentication System

-- Admin User: 
-- Email: admin@carservice.com
-- Password: Admin@123

-- User Registration Format:
{
  "email": "user@example.com",
  "password": "Password@123",
  "firstName": "John",
  "lastName": "Doe",
  "userType": "CUSTOMER"  -- ADMIN, CUSTOMER, EMPLOYEE, VENDOR
}

-- Customer Profile Format:
{
  "name": "John Doe",
  "birthDate": "1990-01-01",
  "contact": "9876543210",
  "address": "123 Street, City"
}

-- Employee Profile Format:
{
  "name": "Employee Name",
  "birthDate": "1990-01-01",
  "vendorId": 1
}

-- Vendor Profile Format:
{
  "name": "Vendor Name",
  "address": "123 Business Street",
  "contact": "9876543210"
}

-- Service Request Format:
{
  "customerId": 1,
  "packageId": 1,
  "vehicleType": "CAR",
  "vehicleModel": "Swift",
  "vehicleBrand": "Maruti",
  "vehicleRegNo": "MH12AB1234",
  "deliveryType": "PICKUP"
}

-- Stock Item Format:
{
  "itemName": "Engine Oil",
  "description": "5W-30 Synthetic",
  "price": 899.00,
  "quantity": 50,
  "category": "Oil"
}