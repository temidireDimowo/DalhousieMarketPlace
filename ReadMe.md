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
- [Test Driven Development](./Documentation/TDD#test-driven-development)
- [Usage Scenarios](./Documentation/#usage-scenarios)
  - [User Authentication](./Documentation/UsageScenario.md#user-authentication)
  - [Listing Management](./Documentation/UsageScenario#listing-management)
  - [Shopping Features](./Documentation/UsageScenario#shopping-features)
  - [Bidding System](./Documentation/UsageScenario#bidding-system)
  - [Messaging and Notifications](./Documentation/UsageScenario#messaging-and-notifications)
  - [Reviews and Ratings](./Documentation/UsageScenario#reviews-and-ratings)
  - [User Preferences](./Documentation/UsageScenario#user-preferences)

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

# Test Driven Development

The project follows Test-Driven Development (TDD) principles. For details, see our [TDD Documentation](./Documentation/TDD.md).

- Backend unit tests are written using JUnit and Mockito
- Integration tests verify component interactions

   To run tests:
   ```bash
   # Backend tests
   cd dalhousie-marketplace-backend
   mvn test

# Test-Driven Development Documentation

## Introduction

This document outlines the Test-Driven Development (TDD) approach used in the Dalhousie Marketplace project after March 3rd, 2025, when the team implemented TDD practices following lab instruction.

## TDD Process

The team followed the standard TDD cycle:

1. **Write a test** - Create a test that defines a function or improvements to a function
2. **Run the test and see it fail** - Verify that the test fails as expected (because the functionality doesn't exist yet)
3. **Write the code** - Implement the minimum amount of code needed to pass the test
4. **Run the test and see it pass** - Verify that the implementation code works as expected
5. **Refactor code** - Clean up the implementation code while ensuring tests still pass

## Key TDD Implementations

### Bidding System Implementation

| TDD Commit | Description | Code Commit | Description |
|------------|-------------|-------------|-------------|
| 5c9db2a61b11cd8377a7338bc96bfd645c4b0dc0 | TDD - Biding Service - Verify bid creation, status updates, and related operations | 96b3b656a646f47536116ba03bedd22a5a29e5bf | feat: Implement complete bidding functionality |
| 622a249c3fdcc55670377afb208ffa579a5acc74 | TDD - Create tests for bid and stats functionality | 1afd8a9e63998534dd8e6d4f66464b3a26870bb1 | Corresponding code for TDD tests |
| 3e643221d0f67d88b33b38b992c415ef1b457542 | Comment out test case | f5ed2b17537963a288c20d87282b0ee7211aef7f | feat: Implement complete bidding functionality |
| a66f5c4c54dec2b77300c105fa240fe74bffc1f4 | TDD Implementation | f670f9e90bd205e738816578f07a0eef019ef639 | feat: improve orders, add download reciepts, add order icon and button to entire app |

### Cart and Listing Service Implementation

| TDD Commit | Description | Code Commit | Description |
|------------|-------------|-------------|-------------|
| 488992a27295526704785970d7be882afdef234d | TDD - Add test for in-active listing in Cart Service and listing Service | 055447d0aeca959c1da2b0e4f03b280f06ebdb6a | Change api frontend api mapping from payment to order |
| 3e73c4a40ac7f3f94f91c5efb64b1b52eb26b3b8 | TDD - Add two new tests for stock update and listItem status | f11ce02621efd995a88fcec59068ee44a52fbf30 | Fix missing setters and getters for Message Model and improve message DTO |
| 3a8c8b216869783d011baaaa2920c775c8f26c5d | Move PaymentServiceTest to src'/test directory | 3a8c8b216869783d011baaaa2920c775c8f26c5d | Move PaymentServiceTest to src'/test directory |
| 54780452df0bb5079f8cb478053c70a797da973f | Refactor OrderService test to test directory | 96b3b656a646f47536116ba03bedd22a5a29e5bf | feat: Implement complete bidding functionality |

### Notification and User Preferences Testing

| TDD Commit | Description | Code Commit | Description |
|------------|-------------|-------------|-------------|
| b13fe503fdbbb68126ef7a9e1e1e259d72df64ae | TDD of User prefrence for notification | a43732dec613c93bf52fd1601842a039bb41d93a | Feat#13: notification for Items and user prefrence setting done |
| 55fcf83cc48cdaf68c673544001ce044f82e12aa | TDD of Notification | a43732dec613c93bf52fd1601842a039bb41d93a | Feat#13: notification for Items and user prefrence setting done |
| 5b0b59ed61f3c1f4f9c9626499fb81217cffef8f | modified test case to check pipeline | 3e8e285d78c1c655b807504f6a52fde1869a418c | Merged Developer branch into ISSUE13_NOTIFICATION |

### Review Service Implementation

| TDD Commit | Description | Code Commit | Description |
|------------|-------------|-------------|-------------|
| 669d8a10f125f07eaccc3a94925fecdeadeee5b9 | TDD have been done for review service layer | 707d69a5cc0b6aaab7b499a6d54bbc0858b8cf2e | Review feature fully implemented |
| ad7947722a90cfc61cda24cd23fb09f0de48cd2e | feat: Review backend implemented | 5ca9339e52516651eeeb6057071be5fcaaa3bd45 | Review feature fully implemented |

### Message Service Testing

| TDD Commit | Description | Code Commit | Description |
|------------|-------------|-------------|-------------|
| 4eccca142659efea0e698d985464532702e77222 | Add MessageServiceTest.java | 811463f359ad773e3f0f1975aafe776cbee942c1 | Build backend API for the chat function |
| 6615acd9d20ba36db783b052eedd72053f96fbcb | Add MessageRepositoryTest.java | 811463f359ad773e3f0f1975aafe776cbee942c1 | Build backend API for the chat function |
| a872a35ed79e4c71fa4449dea7113fc3f6fbd6b6 | Add MessageTest.java | 811463f359ad773e3f0f1975aafe776cbee942c1 | Build backend API for the chat function |
| ba3384d74203f6f9e2af4b7452a219a550d51a89 | Add MessageControllerTest.java | 811463f359ad773e3f0f1975aafe776cbee942c1 | Build backend API for the chat function |
| 071b457c14ed54a2f88d71e22dae7cb6ea27d47e | update the message service test | 4a7aa846f697f11589f380c521a9de2d94987d4a | add listing ID to in the message service |

## Chronological TDD Implementation Timeline

After learning about TDD principles in the lab on March 3rd, 2025, the team began implementing TDD practices across various components:

| Date | TDD Activity | Developer |
|------|--------------|-----------|
| Mar 4, 2025 | Created initial Message service tests | Pratham Bhavsar |
| Mar 12, 2025 | Updated test organization and package structure | Pratham Bhavsar |
| Mar 17, 2025 | Implemented notification and user preference TDD | Kriti Jodhani |
| Mar 17, 2025 | Implemented review service layer TDD | Rafiqul Islam |
| Mar 20, 2025 | Added cart and listing service tests | Temidire Dimowo |
| Mar 21, 2025 | Established bidding service tests | Temidire Dimowo |
| Mar 23, 2025 | Expanded bidding and stats functionality tests | Temidire Dimowo |

## Testing Technologies

The project uses the following testing frameworks and technologies:

- **JUnit 5**: Primary testing framework for unit tests
- **Mockito**: For mocking dependencies in unit tests
- **MockMvc**: For testing Spring MVC controllers
- **AssertJ**: For fluent assertions in tests

## Test Coverage

The team aimed for and maintained a test coverage of:
- **Service Layer**: >85% coverage
- **Controller Layer**: >75% coverage
- **Repository Layer**: >70% coverage

## TDD Benefits Realized

Implementing TDD in our development process yielded several benefits:

1. **Clearer Requirements**: Writing tests first forced clarification of requirements before implementation
2. **Better Design**: Code written to be testable had cleaner interfaces and better separation of concerns
3. **Regression Prevention**: Comprehensive test suites alerted us to regressions when changing features
4. **Documentation**: Tests served as executable documentation of expected system behavior
5. **Confidence**: The team gained confidence in making changes knowing tests would catch issues


## Usage Scenarios

We fulfilled our clients requirements. For details, see our [Usage Scenarios](./Documentation/UsageScenario.md).

# Usage Scenarios

### User Authentication

#### Registration and Email Verification
1. Navigate to the sign-up page
2. Enter your Dalhousie email address, Banner ID, and password
3. Click "Register"
4. Check your email for the verification OTP (One-Time Password)
5. Enter the OTP on the verification page to activate your account

![Sign Up Page](./Documentation/assets/signup.png)

#### Login
1. Navigate to the login page
2. Enter your email and password
3. Click "Login"
4. You will be redirected to the marketplace homepage

![Login Page](./Documentation/assets/loginpage.png)


#### Password Recovery
1. Click "Forgot Password" on the login page
2. Enter your registered email address
3. Check your email for a password reset link
4. Click the link and set a new password

![Login Page](./Documentation/assets/PassworReset.png)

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

![Selling Page](./Documentation/assets/SellingPage.png)

#### Searching for Listings
1. Use the search bar at the top of the marketplace
2. Enter keywords related to the item you're looking for
3. Filter results by category, price range, or listing type
4. Sort results by relevance, price, or date

![Search For Listings](./Documentation/assets/searchfunction.png)


### Shopping Features

#### Adding Items to Cart
1. Browse listings and find an item you want to purchase
2. Click "Add to Cart"
3. Specify the quantity (if applicable)
4. The item will be added to your shopping cart

![Add To Cart](./Documentation/assets/AddToCart.png)

#### Managing Your Cart
1. Click the cart icon to view your shopping cart
2. Update quantities or remove items as needed
3. Proceed to checkout when ready

![Manage Cart](./Documentation/assets/managecart.png)


#### Checkout Process
1. Review the items in your cart
2. Click "Proceed to Checkout"
3. Verify your billing and shipping information

![Checkout](./Documentation/assets/checkout.png)


#### Payment Process
1. After Checkout Process
1. Click "Continue to Payment"
2. Enter your payment details on the secure Stripe checkout page
   a. You can use this test card from "4242424242424242", random number on the CVC and a future date for the expiration date.
3. Once payment is complete, you'll be redirected to an order confirmation page

![Payment](./Documentation/assets/StripeLink.png)


#### Wishlist Management
1. Click the heart icon on any listing to add it to your wishlist
2. View your wishlist by clicking "Wishlist" in the user menu
3. Move items from your wishlist to your cart or remove them

![Checkout](./Documentation/assets/Wishlist.png)



### Bidding System

#### Placing a Bid
1. Find a listing that allows bidding 
2. Click "Place Bid"
3. Enter your bid amount (must be above the starting bid)
4. Optionally add additional terms or notes
5. Submit your bid

![Place a Bid](./Documentation/assets/MakeABid.png)

#### Managing Bids as a Buyer
1. Go to "My Bids" in the user menu
2. View all your active, accepted, and rejected bids
3. For accepted bids, proceed to payment
![Place a Bid](./Documentation/assets/MyBids.png)


#### Managing Bids as a Seller
1. Go to "My Listings" and select a listing with active bids
2. View all bids received for that listing
3. For each bid, you can:
   - Accept the bid (automatically rejects all other bids)
   - Reject the bid
   - Counter with a different price
4. When you accept a bid, the buyer will be notified and can proceed to payment

![Place a Bid](./Documentation/assets/ManageBids.png)


#### Finalizing Auction (Auto-select highest bid)
1. Go to "My Listings" and select a listing with multiple bids
2. Click "Finalize Auction"
3. The system will automatically select the highest bid as the winner
4. The winning bidder will be notified and can proceed to payment

![Place a Bid](./Documentation/assets/FinalizeBids.png)

### Messaging and Notifications

#### Sending a Message & Viewing and Responding to Messages
   #### Sending a Message
   1. Navigate to a listing
   2. Click "Chat"
   3. Type your message
   4. Click "Send"

   #### Viewing and Responding to Messages
   1. Go to "Messages" in the user menu
   2. Select a conversation from the list
   3. View the message history
   4. Type your response and send

   ![Chat](./Documentation/assets/Chat.png)



#### Notifications
- Real-time notifications appear for:
  - New messages
  - Bid updates (accepted, rejected, or countered)
  - New listings that match your interests
  - Order status changes

![Notification](./Documentation/assets/Notification.png)


#### Notification Preferences
1. Go to "Settings" > "Notification Preferences"
2. Toggle which types of notifications you want to receive:
   - Message notifications
   - Bid notifications
   - New listing notifications

![NotifPref](./Documentation/assets/NotifPref.png)

### Reviews and Ratings

#### Writing a Review
1. Go to "My Orders" in the user menu
2. Find a completed order
3. Click "Write a Review"
4. Rate the item from 1-5 stars
5. Write your review comments
6. Submit your review
![Writing a Review ](./Documentation/assets/SubReview.png)


#### Viewing Reviews
1. Navigate to any listing
2. Scroll down to the "Reviews" section
3. View all reviews left by previous buyers
4. See the overall rating for the listing
![View a Review ](./Documentation/assets/ViewReview.png)


### User Preferences

#### Updating Profile Information
1. Go to "Settings" > "Edit Profile"
2. Update your profile information
3. Click "Save Changes"
![Updating Profile Information](./Documentation/assets/UserPref.png)


#### Managing Notification Preferences
1. Go to "Settings" > "Notification Preferences"
2. Enable or disable different types of notifications
3. Click "Save Preferences"
![NotifPref](./Documentation/assets/NotifPref.png)


#### Viewing Account Statistics
1. Navigate to "Dashboard" by clicking on the logo by the top-left.
2. View your account statistics:
   - As a seller: number of listings, items sold, average rating
   - As a buyer: items purchased, active bids, reviews given
![Dashbaord](./Documentation/assets/Dashbaord.png)



