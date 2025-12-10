# Hotel Booking System API

A RESTful API for managing hotel inventory, built with Spring Boot and Java 17. This system provides endpoints for retrieving hotel details, managing hotel inventory, and searching for hotels based on proximity to city centers.

## 🚀 Features

- **Hotel Management**: Retrieve and manage hotel information
- **Soft Delete**: Hotels are logically deleted (not physically removed)
- **Distance-Based Search**: Find hotels closest to city centers using Haversine formula
- **City Management**: Manage city information with center coordinates
- **Rating System**: Calculate and retrieve average hotel ratings by city

## 📋 API Endpoints

### Hotel Endpoints

#### Get All Hotels
```
GET /hotel
```
Returns a list of all hotels in the system.

#### Get Hotel by ID
```
GET /hotel/{id}
```
Returns detailed information about a specific hotel including:
- Hotel details (id, name, rating, address, coordinates)
- City information (id, name, city center coordinates)

**Response Codes:**
- `200 OK`: Hotel found
- `404 Not Found`: Hotel doesn't exist or is deleted

#### Create Hotel
```
POST /hotel
Content-Type: application/json

{
  "name": "Hotel Name",
  "rating": 9.2,
  "city": { "id": 1 },
  "address": "Hotel Address",
  "latitude": 52.364799,
  "longitude": 4.908971
}
```

#### Delete Hotel (Soft Delete)
```
DELETE /hotel/{id}
```
Logically deletes a hotel by setting the `deleted` flag to `true`. The hotel remains in the database but is excluded from search results and individual hotel retrieval.

**Response Codes:**
- `200 OK`: Hotel successfully deleted
- `404 Not Found`: Hotel doesn't exist

### Search Endpoints

#### Search Hotels by Distance
```
GET /search/{cityId}?sortBy=distance
```
Returns up to 3 hotels closest to the city center, sorted by distance using the Haversine formula.

**Query Parameters:**
- `sortBy`: Must be `"distance"` (required)

**Response Codes:**
- `200 OK`: Search successful (may return empty array if no hotels found)
- `400 Bad Request`: Invalid `sortBy` parameter
- `404 Not Found`: City doesn't exist

**Example Response:**
```json
[
  {
    "id": 6,
    "name": "Raymond of Amsterdam Hotel",
    "rating": null,
    "latitude": 52.3773989,
    "longitude": 4.8846443,
    "address": "22 High Avenue",
    "city": {
      "id": 1,
      "name": "Amsterdam",
      "cityCentreLatitude": 52.36878,
      "cityCentreLongitude": 4.903303
    }
  },
  ...
]
```

### City Endpoints

#### Get All Cities
```
GET /city
```

#### Create City
```
POST /city
Content-Type: application/json

{
  "name": "Amsterdam",
  "cityCentreLatitude": 52.36878,
  "cityCentreLongitude": 4.903303
}
```

### Rating Endpoints

#### Get Average Rating by City
```
GET /rating/city/{cityId}
```
Returns the average rating and number of ratings for hotels in a specific city.

## 🛠️ Technology Stack

- **Java**: 17
- **Spring Boot**: 3.1.4
- **Spring Data JPA**: For database operations
- **H2 Database**: In-memory database for development
- **Maven**: Build and dependency management
- **JUnit 5**: Testing framework

## 📦 Prerequisites

- Java 17 or higher
- Maven 3.6+ (or use Maven Wrapper)
- Git

## 🔧 Installation & Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/Kakashi54321/Hotel-Booking-System.git
   cd Hotel-Booking-System
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

   The API will be available at `http://localhost:8000`

## 🧪 Running Tests

Run all tests:
```bash
mvn test
```

## 📊 Database Schema

### Hotel Table
- `id`: Primary key (auto-generated)
- `name`: Hotel name
- `rating`: Hotel rating (nullable)
- `city_id`: Foreign key to city table
- `address`: Hotel address
- `latitude`: Hotel latitude coordinate
- `longitude`: Hotel longitude coordinate
- `deleted`: Soft delete flag (default: false)

### City Table
- `id`: Primary key (auto-generated)
- `name`: City name
- `city_centre_latitude`: City center latitude coordinate
- `city_centre_longitude`: City center longitude coordinate

## 🔍 Distance Calculation

The system uses the **Haversine formula** to calculate the great-circle distance between two points on Earth (hotel location and city center). This provides accurate distance measurements for sorting hotels by proximity to city centers.

**Formula:**
```
a = sin²(Δφ/2) + cos(φ1) × cos(φ2) × sin²(Δλ/2)
c = 2 × atan2(√a, √(1−a))
d = R × c
```
Where:
- φ is latitude
- λ is longitude
- R is Earth's radius (6371 km)
- d is the distance

## 🎯 Key Features Implementation

### Soft Delete
- Hotels are never physically deleted from the database
- Deleted hotels (`deleted = true`) are excluded from:
  - Individual hotel retrieval (`GET /hotel/{id}`)
  - Search results (`GET /search/{cityId}`)
- Existing endpoints (`GET /hotel`, rating endpoints) maintain backward compatibility

### Error Handling
- **404 Not Found**: Resource doesn't exist
- **400 Bad Request**: Invalid request parameters
- **500 Internal Server Error**: Server-side errors

## 📝 Project Structure

```
src/
├── main/
│   ├── java/com/booking/recruitment/hotel/
│   │   ├── controller/      # REST controllers
│   │   ├── service/         # Business logic
│   │   ├── repository/      # Data access layer
│   │   ├── model/           # Entity models
│   │   ├── exception/       # Custom exceptions
│   │   └── dto/             # Data transfer objects
│   └── resources/
│       ├── application.yaml # Application configuration
│       └── data.sql         # Initial data
└── test/
    └── java/                # Test classes
```

## 🧩 API Examples

### Get Hotel by ID
```bash
curl -X GET "http://localhost:8000/hotel/1"
```

### Delete Hotel
```bash
curl -X DELETE "http://localhost:8000/hotel/1"
```

### Search Hotels by Distance
```bash
curl -X GET "http://localhost:8000/search/1?sortBy=distance"
```

### Create Hotel
```bash
curl -X POST "http://localhost:8000/hotel" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Grand Hotel",
    "rating": 8.5,
    "city": {"id": 1},
    "address": "123 Main St",
    "latitude": 52.36878,
    "longitude": 4.903303
  }'
```

## ✅ Testing

The project includes comprehensive test coverage:
- **Unit Tests**: Service layer tests
- **Integration Tests**: Controller tests with MockMvc
- **Test Coverage**: 15 tests covering all endpoints and edge cases

All tests pass successfully ✅

## 📄 License

This project is part of a technical assessment.

## 👤 Author

**Nilesh Prasad**
- GitHub: [@Kakashi54321](https://github.com/Kakashi54321)
- Email: nileshprasad54321@gmail.com

## 🙏 Acknowledgments

- Booking.com for the technical assessment challenge
- Spring Boot community for excellent documentation

