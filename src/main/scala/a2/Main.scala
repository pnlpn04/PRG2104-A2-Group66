package a2
import a2.io.CsvLoader
import a2.report.DataQualityReport
import a2.report.AnalysisReport
import a2.analysis.{Analysis, Q1, Q2, Q3, Q4}
import a2.model.AnalysisResult

/** Entry point of the restaurant data analytics application. */
object Main:
  private val DefaultPath = "data/dataset.csv"

  /** Loads the dataset and displays its data-quality results. */
  def main(args: Array[String]): Unit =
    val path = args.headOption.getOrElse(DefaultPath)

    CsvLoader.loadOrders(path) match
      case Right(result) =>
        println(DataQualityReport.format(result))

        val analyses: List[Analysis[AnalysisResult]] =
          List(new Q1, new Q2, new Q3, new Q4)

        analyses.foreach { analysis =>
          val answer = analysis.run(result.orders)
          println(AnalysisReport.format(analysis.name, answer))
      }

      case Left(error) =>
        Console.err.println(s"Unable to load dataset: $error")
