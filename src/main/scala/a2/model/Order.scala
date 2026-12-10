package a2.model

/** Stores the details of one valid order. */
case class Order (customerId: String, restaurantName: String, cuisineType: String, costOfTheOrder: Double, dayOfTheWeek: String, deliveryTime: Double)
