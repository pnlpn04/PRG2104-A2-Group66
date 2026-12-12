package a2.analysis

import a2.model.Order

/** Calculate Q1 and Q2 using immutable collections */
object StreamingAnalysis:

  /** Store the totals needed for Q1 and Q2 */
  case class State(
                  restaurantTotals: Map[String, Double],
                  cuisineTotals: Map[String, (Double, Int)]
                  )

  val initial: State = State(
    Map.empty[String, Double],
    Map.empty[String, (Double, Int)]
  )

  /** Update Q1 and Q2 */
  def update(state: State, order: Order): State =

    /** Q1: Add the order cost to the restaurant total  */
    val restaurant = order.restaurantName
    val restaurantTotal =
      state.restaurantTotals.getOrElse(restaurant, 0.0) + order.costOfTheOrder

    val newRestaurantTotals =
      state.restaurantTotals.updated(restaurant, restaurantTotal)

    /** Q2: Update the total cost and order count for the cuisine */
    val cuisine = order.cuisineType
    val (total, count) =
      state.cuisineTotals.getOrElse(cuisine, (0.0 , 0))

    val newCuisineTotals =
      state.cuisineTotals.updated(
        cuisine, (total + order.costOfTheOrder, count + 1)
      )

    /** Return a new state without changing the original */
    State(newRestaurantTotals, newCuisineTotals)

  /** Find the top 4 restaurants for Q1 */
  def q1(state: State): List[(String, Double)] =
    state.restaurantTotals.toList
      .sortBy { case (restaurant, total) =>
        CollectionHelpers.rankingKey(total, restaurant) }
      .take(4)
      
  /** Calculate the average cost per cuisine for Q2 */
  def q2(state: State): List[(String, Double)] =
    state.cuisineTotals.toList
      .map { case (cuisine, (total, count)) => (cuisine, total / count)
      }
      .sortBy(_._1)
      







