# Class diagram
```mermaid
classDiagram
  User <|-- Customer
  User <|-- Captain
  Vehicle <|-- Bike
  Vehicle <|-- Auto
  Vehicle <|-- Cab
  Cab <|-- CabEconomy
  Cab <|-- CabPremium
  Captain *-- Vehicle
  Ride o-- Customer
  Ride o-- Captain
  Payable <|.. CashPayment
  Payable <|.. UpiPayment
  Payable <|.. WalletPayment
  Notifier <|.. PushNotifier
  Notifier <|.. SmsNotifier
  Vehicle : calculateBaseFare()
  Ride : start(), cancel(), complete()
  RideService --> MatchingService
  RideService --> FareService
```
