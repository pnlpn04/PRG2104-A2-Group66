package a2.analysis
import a2.model.{Order, AnalysisResult, ResultCell}

/** Calculate Q1 and Q2 using immutable collections */
object StreamingAnalysis:

  /** Store the totals needed for Q1 and Q2 */
  case class State(
                  restaurantTotals: Map[String, Double],
                  cuisineTotals: Map[String, (Double, Int)]
                  )

  /** Create the initial state with empty restaurant and cuisine totals */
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

  /** Finds the top 4 restaurants by total order cost. */
  def q1(state: State): AnalysisResult =
    val topFour = state.restaurantTotals.toList
      .sortBy { case (restaurant, total) =>
        CollectionHelpers.rankingKey(total, restaurant)
      }
      .take(AnalysisParameters.TopRestaurantCount)

    val results = topFour.zipWithIndex.map {
      case ((restaurant, total), index) =>
        List(
          ResultCell.WholeNumber(index + 1),
          ResultCell.Text(restaurant),
          ResultCell.Decimal(total)
        )
    }

    AnalysisResult(results)

  /** Calculates the average order cost for each cuisine. */
  def q2(state: State): AnalysisResult =
    val averages = state.cuisineTotals.toList
      .map { case (cuisine, (total, count)) =>
        (cuisine, total / count)
      }
      .sortBy(_._1)

    val results = averages.map {
      case (cuisine, average) =>
        List(
          ResultCell.Text(cuisine),
          ResultCell.Decimal(average)
        )
    }

    AnalysisResult(results)

      







