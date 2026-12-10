package a2.report
import a2.model.AnalysisResult
import a2.model.ResultCell

/** Formats analytical results in the required output format. */
object AnalysisReport:

  /** Formats a value based on its type. */
  private def formatCell(cell: ResultCell): String =
    cell match
      case ResultCell.Text(value) =>
        value

      case ResultCell.WholeNumber(value) =>
        value.toString

      case ResultCell.Decimal(value) =>
        f"$value%.2f"

  /** Adds the question header and formats each result row. */
  def format(name: String, result: AnalysisResult): String =
    val header = s"== $name =="

    val lines = result.rows.map { row =>
      row.map(formatCell).mkString("|")
    }

    (header :: lines).mkString("\n")
