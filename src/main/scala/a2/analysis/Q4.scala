package a2.analysis

import a2.model.{Order, AnalysisResult, ResultCell}

/** Calculate the percentage of repeat customers across day categories */
class Q4 extends Analysis[AnalysisResult]:
  private val PercentageMultiplier = 100.0

  /** Return the analysis name */
  override def name: String = "Q4"

  /** Calculate the percentage of customers ordering in multiple periods */
  override def run(rows: Seq[Order]): AnalysisResult =

    val grouped = rows.groupBy(_.customerId)

    val totalCustomer = grouped.size

    /** Count customers who ordered in both Weekday and Weekend */
    val repeatCustomer = grouped.count {
      case (_, orders) =>
        // ai-assisted: #3 (D)
        /** Get the order periods for each customer */
        val periods = orders.map(_.dayOfTheWeek).toSet
        periods.size > 1
    }

    /** Calculate the repeat customer percentage and return 0.0 if there are no customer */
    val repeatRate =
      if totalCustomer == 0 then
        0.0
      else
        repeatCustomer.toDouble / totalCustomer * PercentageMultiplier

    val result = List(
      List(
        ResultCell.Text("repeat_rate"),
        ResultCell.Decimal(repeatRate)
      )
    )

    AnalysisResult(result)




