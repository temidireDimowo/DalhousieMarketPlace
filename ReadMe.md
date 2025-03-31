# Dalhousie Marketplace

An online marketplace application designed for Dalhousie University community members to buy, sell, and trade items. This platform supports various e-commerce features including regular listings, bidding, reviews, messaging between users, and secure payments.

## Table of Contents

- [Features](#features)
- [Technology Stack](#technology-stack)
- [Dependencies](#dependencies)
- [Build and Deployment Instructions](#build-and-deployment-instructions)
  - [Backend Setup](#backend-setup)
  - [Frontend Setup](#frontend-setup)
  - [Database Setup](#database-setup)
  - [External Services Configuration](#external-services-configuration)
- [Usage Scenarios](#usage-scenarios)
  - [User Authentication](#user-authentication)
  - [Listing Management](#listing-management)
  - [Shopping Features](#shopping-features)
  - [Bidding System](#bidding-system)
  - [Messaging and Notifications](#messaging-and-notifications)
  - [Reviews and Ratings](#reviews-and-ratings)
  - [User Preferences](#user-preferences)

## Features

- **User Authentication**: Secure email-based registration and login with email verification
- **Listing Management**: Create, view, search, and manage product listings with images
- **Shopping Features**: Shopping cart, wishlist, and secure checkout process
- **Bidding System**: Place bids on items, counteroffer, and finalize auctions
- **Messaging**: Real-time messaging between buyers and sellers
- **Reviews & Ratings**: Post and view reviews after completing purchases
- **Notifications**: Real-time notifications for various system events
- **User Profiles**: View and manage user profiles with statistics
- **Payment Processing**: Secure payment through Stripe integration
- **Responsive Design**: Works on desktop and mobile devices

## Technology Stack

- **Backend**: Java with Spring Boot
- **Frontend**: React 
- **Database**: MySQL
- **Security**: Spring Security with JWT authentication
- **Real-time Communication**: WebSocket with STOMP
- **Payment Processing**: Stripe API
- **Email Service**: Spring Mail

## Dependencies

### Backend Dependencies

The project uses Maven for dependency management. The main dependencies include:

- **Spring Boot**: Web, Security, Data JPA, WebSocket, Mail
- **Database**: MySQL Connector
- **Security**: JWT (JSON Web Token)
- **Payment Processing**: Stripe Java SDK
- **Utilities**: Lombok, Jackson

### System Requirements

- Java JDK 17 or higher
- Maven 3.8 or higher
- MySQL 8.0 or higher
- Node.js 14.x or higher (for frontend)
- npm 6.x or higher (for frontend)

### Installing Dependencies

#### Java and Maven
```bash
# For Ubuntu/Debian
sudo apt update
sudo apt install openjdk-17-jdk maven

# For macOS (using Homebrew)
brew install openjdk@17 maven

# Verify installation
java -version
mvn -version
```

#### MySQL
```bash
# For Ubuntu/Debian
sudo apt update
sudo apt install mysql-server

# For macOS (using Homebrew)
brew install mysql

# Start MySQL service
sudo systemctl start mysql   # Linux
brew services start mysql    # macOS

# Secure MySQL installation
sudo mysql_secure_installation
```

#### Node.js and npm (for frontend)
```bash
# For Ubuntu/Debian
curl -fsSL https://deb.nodesource.com/setup_16.x | sudo -E bash -
sudo apt install nodejs

# For windows using Docker image

# Pull the Node.js Docker image:
docker pull node:22-alpine
# Create a Node.js container and start a Shell session:
docker run -it --rm --entrypoint sh node:22-alpine
# Verify the Node.js version:
node -v # Should print "v22.14.0".
# Verify npm version:
npm -v # Should print "10.9.2".


# For macOS (using Homebrew)
brew install node

# Verify installation
node -v
npm -v
```

## Build and Deployment Instructions

### Backend Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/your-username/dalhousie-marketplace-backend.git
   cd dalhousie-marketplace-backend
   ```

2. **Configure application properties**
   
   Create or modify `src/main/resources/application.properties`:
   ```properties
   # Database Configuration
   spring.datasource.url=jdbc:mysql://localhost:3306/dalhousie_marketplace?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
   spring.datasource.username=your_mysql_username
   spring.datasource.password=your_mysql_password
   spring.jpa.hibernate.ddl-auto=update
   spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
   
   # JWT Configuration
   jwt.secret=your_jwt_secret_key
   jwt.expiration=3600000
   
   # Stripe API Keys
   stripe.api.key=your_stripe_secret_key
   stripe.webhook.secret=your_stripe_webhook_secret
   
   # Email Configuration
   spring.mail.host=smtp.gmail.com
   spring.mail.port=587
   spring.mail.username=your_email@gmail.com
   spring.mail.password=your_app_password
   spring.mail.properties.mail.smtp.auth=true
   spring.mail.properties.mail.smtp.starttls.enable=true
   
   # File Upload Configuration
   spring.servlet.multipart.max-file-size=10MB
   spring.servlet.multipart.max-request-size=10MB
   
   # Application Base URL (for email links and Stripe redirects) 
   Kindly note that if you deployed the application on a local server like 172.*.** you should point to your specific url
   app.base-url=http://localhost:3000

   
   ```

3. **Build the application**
   ```bash
   mvn clean package -DskipTests
   ```

4. **Run the application**
   ```bash
   java -jar target/dalhousie-marketplace-backend-0.0.1-SNAPSHOT.jar
   ```

   Alternatively, you can run using Maven:
   ```bash
   mvn spring-boot:run
   ```

### Database Setup

1. **Create MySQL database**
   ```sql
   CREATE DATABASE dalhousie_marketplace;
   CREATE USER 'marketplace_user'@'localhost' IDENTIFIED BY 'your_password';
   GRANT ALL PRIVILEGES ON dalhousie_marketplace.* TO 'marketplace_user'@'localhost';
   FLUSH PRIVILEGES;
   ```

2. **Database schema initialization**
   
   The application will automatically create the database schema using JPA/Hibernate when started for the first time with `spring.jpa.hibernate.ddl-auto=update` in application.properties.

### External Services Configuration

#### Setting up Stripe

1. Create a Stripe account at https://stripe.com
2. Get your API keys from the Stripe Dashboard
3. Add your Stripe secret key to `application.properties`
4. Set up webhook endpoints (for payment notifications)
   ```
   Webhook endpoint: ********************
   Events to listen for: payment_intent.succeeded, payment_intent.payment_failed, checkout.session.completed
   ```

#### Setting up Email Service

1. If using Gmail:
   - Enable 2-Step Verification for your Google account
   - Generate an App Password: Google Account > Security > App Passwords
   - Use this app password in your `application.properties`

### Frontend Setup

The frontend code is  in the dalhousie-marketplace-frontend sub-folder 

1. **Clone the frontend repository**
   ```bash
   git clone https://git.cs.dal.ca/courses/2025-winter/csci-5308/group03/-/tree/Main/dalhousie-marketplace-frontend
   cd dalhousie-marketplace-frontend
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Configure environment variables**
   
   Create a `.env` file:
   ```
   REACT_APP_API_URL=http://localhost:8080/api
   REACT_APP_WEBSOCKET_URL=ws://localhost:8080/ws
   ```

4. **Run the development server**
   ```bash
   npm start
   ```

## TDD - Test Driven Development 

The project follows Test-Driven Development (TDD) principles. For details, see our [TDD Documentation](./Documentation/TDD.md).

- Backend unit tests are written using JUnit and Mockito
- Integration tests verify component interactions

   To run tests:
   ```bash
   # Backend tests
   cd dalhousie-marketplace-backend
   mvn test


## Usage Scenarios

### User Authentication

#### Registration and Email Verification
1. Navigate to the sign-up page
2. Enter your Dalhousie email address, Banner ID, and password
3. Click "Register"
4. Check your email for the verification OTP (One-Time Password)
5. Enter the OTP on the verification page to activate your account

#### Login
1. Navigate to the login page
2. Enter your email and password
3. Click "Login"
4. You will be redirected to the marketplace homepage

#### Password Recovery
1. Click "Forgot Password" on the login page
2. Enter your registered email address
3. Check your email for a password reset link
4. Click the link and set a new password

### Listing Management

#### Creating a New Listing
1. Click "Create Listing" in the navigation menu
2. Fill in the listing details:
   - Title and description
   - Category
   - Price
   - Quantity available
   - Toggle "Allow Bidding" if you want to accept bids
   - Set a starting bid price (if bidding is enabled)
3. Upload images (up to 5 images)
4. Click "Create Listing"

#### Viewing and Managing Your Listings
1. Navigate to "My Listings" in the user menu
2. View all your listings with their current status
3. Edit, deactivate, or delete listings using the action buttons
4. For sold items, view the order details and buyer information

#### Searching for Listings
1. Use the search bar at the top of the marketplace
2. Enter keywords related to the item you're looking for
3. Filter results by category, price range, or listing type
4. Sort results by relevance, price, or date

### Shopping Features

#### Adding Items to Cart
1. Browse listings and find an item you want to purchase
2. Click "Add to Cart"
3. Specify the quantity (if applicable)
4. The item will be added to your shopping cart

#### Managing Your Cart
1. Click the cart icon to view your shopping cart
2. Update quantities or remove items as needed
3. Proceed to checkout when ready

#### Checkout Process
1. Review the items in your cart
2. Click "Proceed to Checkout"
3. Verify your billing and shipping information
4. Click "Continue to Payment"
5. Enter your payment details on the secure Stripe checkout page
6. Once payment is complete, you'll be redirected to an order confirmation page

#### Wishlist Management
1. Click the heart icon on any listing to add it to your wishlist
2. View your wishlist by clicking "Wishlist" in the user menu
3. Move items from your wishlist to your cart or remove them

### Bidding System

#### Placing a Bid
1. Find a listing that allows bidding 
2. Click "Place Bid"
3. Enter your bid amount (must be above the starting bid)
4. Optionally add additional terms or notes
5. Submit your bid

#### Managing Bids as a Buyer
1. Go to "My Bids" in the user menu
2. View all your active, accepted, and rejected bids
3. For accepted bids, proceed to payment

#### Managing Bids as a Seller
1. Go to "My Listings" and select a listing with active bids
2. View all bids received for that listing
3. For each bid, you can:
   - Accept the bid (automatically rejects all other bids)
   - Reject the bid
   - Counter with a different price
4. When you accept a bid, the buyer will be notified and can proceed to payment

#### Finalizing Auction (Auto-select highest bid)
1. Go to "My Listings" and select a listing with multiple bids
2. Click "Finalize Auction"
3. The system will automatically select the highest bid as the winner
4. The winning bidder will be notified and can proceed to payment

### Messaging and Notifications

#### Sending a Message
1. Navigate to a listing
2. Click "Contact Seller"
3. Type your message
4. Click "Send"

#### Viewing and Responding to Messages
1. Go to "Messages" in the user menu
2. Select a conversation from the list
3. View the message history
4. Type your response and send

#### Notifications
- Real-time notifications appear for:
  - New messages
  - Bid updates (accepted, rejected, or countered)
  - New listings that match your interests
  - Order status changes

#### Notification Preferences
1. Go to "Settings" > "Notification Preferences"
2. Toggle which types of notifications you want to receive:
   - Message notifications
   - Bid notifications
   - New listing notifications

### Reviews and Ratings

#### Writing a Review
1. Go to "My Orders" in the user menu
2. Find a completed order
3. Click "Write a Review"
4. Rate the item from 1-5 stars
5. Write your review comments
6. Submit your review

#### Viewing Reviews
1. Navigate to any listing
2. Scroll down to the "Reviews" section
3. View all reviews left by previous buyers
4. See the overall rating for the listing

### User Preferences

#### Updating Profile Information
1. Go to "Settings" > "Edit Profile"
2. Update your profile information
3. Click "Save Changes"

#### Managing Notification Preferences
1. Go to "Settings" > "Notification Preferences"
2. Enable or disable different types of notifications
3. Click "Save Preferences"

#### Viewing Account Statistics
1. Go to "Dashboard" in the user menu
2. View your account statistics:
   - As a seller: number of listings, items sold, average rating
   - As a buyer: items purchased, active bids, reviews given
