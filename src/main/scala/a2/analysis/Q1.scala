package a2.analysis

import a2.model.{Order, AnalysisResult, ResultCell}

/** Find the top 4 restaurants by total order cost */
class Q1 extends Analysis[AnalysisResult]:

  /** Return the analysis name */
  override def name: String = "Q1"

  /** Calculate and rank the restaurant total order costs  */
  override def run(rows: Seq[Order]): AnalysisResult =

    /** Group orders by restaurant and calculate total order costs */
    val totals = rows.groupMapReduce(_.restaurantName)(
      _.costOfTheOrder
    )(_ + _).toList

    /** Select the top 4 restaurants based on the total order cost */
    val topFour = CollectionHelpers.topN(
      totals,
      AnalysisParameters.TopRestaurantCount
    ) {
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


