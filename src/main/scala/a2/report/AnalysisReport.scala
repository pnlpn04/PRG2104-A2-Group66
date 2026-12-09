package a2.report
import a2.model.AnalysisResult
import a2.model.ResultCell

/** Formats analytical results in the required output format. */
object AnalysisReport:

  /** Converts a typed result cell into formatted text. */
  private def formatCell(cell: ResultCell): String =
    cell match
      case ResultCell.Text(value) =>
        value

      case ResultCell.WholeNumber(value) =>
        value.toString

      case ResultCell.Decimal(value) =>
        f"$value%.2f"

  /** Formats an analysis header and its result rows. */
  def format(name: String, result: AnalysisResult): String =
    val header = s"== $name =="

    val lines = result.rows.map { row =>
      row.map(formatCell).mkString("|")
    }

    (header :: lines).mkString("\n")
