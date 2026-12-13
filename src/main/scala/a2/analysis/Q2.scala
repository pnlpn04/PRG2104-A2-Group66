package a2.analysis

import a2.model.{Order, AnalysisResult, ResultCell}

/** Calculate the mean order cost for each cuisine */
class Q2 extends Analysis[AnalysisResult]:

  /** Return the analysis name */
  override def name: String = "Q2"

  /** Calculates mean costs and sort the cuisines alphabetically */
  override def run(rows: Seq[Order]): AnalysisResult =

    val grouped = rows.groupBy(_.cuisineType)

    /** Calculate the mean order cost for each cuisine */
    val averages = grouped.toList.flatMap {
      case (cuisine, orders) =>
        val average = CollectionHelpers.mean(orders)(_.costOfTheOrder)
        
        /** Store the cuisine type together with its average cost */
        average.map(value => (cuisine, value))
    }

    /** Sort the cuisine types in alphabetical order */
    val sorted = averages.sortBy(_._1)
    
    val results = sorted.map {
      case (cuisine, average) =>
        List(
          ResultCell.Text(cuisine),
          ResultCell.Decimal(average)
        )
    }

    AnalysisResult(results)




