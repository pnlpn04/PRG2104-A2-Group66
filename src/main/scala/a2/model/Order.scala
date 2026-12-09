
package a2.model

/** Represents a valid food order from the restaurant dataset */
case class Order (customerId: String, restaurantName: String, cuisineType: String, costOfTheOrder: Double, dayOfTheWeek: String, deliveryTime: Double)
