package a2.analysis

import a2.model.{Order, AnalysisResult, ResultCell}

/** Find the top 4 restaurants by total order cost */
class Q1 extends Analysis[AnalysisResult]:

  override def name: String = "Q1"

  /** Calculate and rank the restaurant total order costs  */
  override def run(rows: Seq[Order]): AnalysisResult =

    /** Group orders according to restaurant name */
    val grouped = rows.groupBy(_.restaurantName)

    /** Calculate total order cost for each restaurant */
    val totals = grouped.toList.map {
        case (restaurant, orders) =>
          val total = orders.map(_.costOfTheOrder).sum
          (restaurant, total)
      }

    /** Select the top 4 restaurants based on the total order cost */
    val topFour = CollectionHelpers.topN(totals, 4) {
      case (restaurant, total) =>
        CollectionHelpers.rankingKey(total, restaurant)
    }

    /** Add the rank and convert the results into cells */
    val results = topFour.zipWithIndex.map {
      case ((restaurant, total), index) =>
        List(
          ResultCell.WholeNumber(index + 1),
          ResultCell.Text(restaurant),
          ResultCell.Decimal(total)
        )
    }.toList

    AnalysisResult(results)


