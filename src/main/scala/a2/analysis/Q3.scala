package a2.analysis

import a2.model.{Order, AnalysisResult, ResultCell}

/** Find the top 30% of restaurants with below average delivery time */
class Q3 extends Analysis[AnalysisResult]:

  /** Return the analysis name */
  override def name: String = "Q3"

  /** Rank the restaurants by mean cost and filter them by delivery time */
  override def run(rows: Seq[Order]): AnalysisResult =

    val grouped = rows.groupBy(_.restaurantName)

    // ai-assisted: #5 (R)
    /** Calculate both averages in one traversal of each restaurant group */
    val averages = grouped.toList.map {
      case (restaurant, orders) =>

        val (totalCost, totalDelivery, count) =
          orders.foldLeft((0.0, 0.0, 0)) {
            case ((cost, delivery, count), order) =>
              (
                cost + order.costOfTheOrder,
                delivery + order.deliveryTime,
                count + 1
              )
          }

        val avgCost = totalCost / count
        val avgDelivery = totalDelivery / count

        (restaurant, avgCost, avgDelivery)
    }

    /** Calculate the overall mean of restaurant delivery averages */
    val threshold = CollectionHelpers.mean(averages)(_._3)

    /** Calculate the number of restaurants in top 30% and round up */
    val topCount = math.ceil(
      averages.size * AnalysisParameters.TopRestaurantFraction
    ).toInt

    /** Select the top 30% based on mean order cost */
    val topRestaurant = CollectionHelpers.topN(averages, topCount) {
      case (restaurant, cost, _) =>
        CollectionHelpers.rankingKey(cost, restaurant)
    }
  
    /** Keep restaurants with faster average delivery time */
    val filtered = threshold.toList.flatMap { limit =>
      topRestaurant.filter {
        case (_, _, delivery) => delivery < limit
      }
    }

    val results = filtered.map {
      case (restaurant, cost, delivery) =>
        List(
          ResultCell.Text(restaurant),
          ResultCell.Decimal(cost),
          ResultCell.Decimal(delivery)
        )
    }.toList

    AnalysisResult(results)




