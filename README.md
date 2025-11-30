**Overview**

The Payment Processing Service is a backend microservice designed to manage the complete lifecycle of payments, from request initiation to final settlement. It interacts with a Validation Service, integrates with PayPal (Create Order & Capture Order APIs), includes a reconciliation system, and uses a circuit breaker pattern to ensure resilient API calls.

This project demonstrates state management, microservices communication, API integration, reconciliation logic, and fault tolerance in a real-world payment system.

**Payment Lifecycle Flow**

**Request Received → Status: CREATED**
Validation Service sends a payment request.
Service creates a payment record and returns a unique PaymentId with status CREATED.

**Initiation → Status: INITIATED**
Validation Service calls Initiate API.
Status updated to INITIATED.
CreateOrder API called with PayPal to create the payment order.

**Provider Response → Status: PENDING / FAILED**
If PayPal returns a valid redirect URL and orderId, status is PENDING.
On error, status is set to FAILED.

**PayPal approves the payment.
Validation Service sends a capture request.

Capture Request → Status: APPROVED**

**Status updated to APPROVED.**
CaptureOrder API is called on PayPal.
Calls are protected by a Circuit Breaker to handle provider downtime or failures gracefully.
Successful Capture → Status: COMPLETED
If PayPal confirms the capture as COMPLETED, status is finalized.


**Features**

1.End-to-end payment lifecycle management

2.Integration with PayPal CreateOrder & CaptureOrder APIs

3.Microservices communication with Validation Service

4.Transaction-safe status updates

5.Circuit Breaker implementation for resilient API calls

6.exception handling

Tech Stack

Backend: Java, Spring Boot
API Integration: PayPal REST APIs
Resilience: Circuit Breaker (Resilience4j / Spring Cloud)
Database:MySQL
Build Tool: Maven
Testing: JUnit, Mockito
cloud : deployed into AWS
used Scretes manager and RDS 

**Key Takeaways**
Shows end-to-end payment lifecycle management
Demonstrates real-world microservices integration
Implements stateful transaction flow with reconciliation
Adds resilience with Circuit Breaker to handle provider failures
Improves reliability and reduces potential payment failures
