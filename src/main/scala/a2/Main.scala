package a2
import a2.io.CsvLoader
import a2.report.DataQualityReport

/** Entry point of the restaurant data analytics application. */
object Main:
  private val DefaultPath = "data/dataset.csv"

  /** Loads the dataset and displays its data-quality results. */
  def main(args: Array[String]): Unit =
    val path = args.headOption.getOrElse(DefaultPath)

    CsvLoader.loadOrders(path) match
      case Right(result) =>
        println(DataQualityReport.format(result))

      case Left(error) =>
        Console.err.println(s"Unable to load dataset: $error")
