package a2.report

import a2.model.LoadResult

/** Formats the data-quality results of CSV processing. */
object DataQualityReport:

  /** Returns the data-quality results in the required format. */
  def format(result: LoadResult): String =
    List(
      "== DATA QUALITY ==",
      s"read|${result.read}",
      s"accepted|${result.accepted}",
      s"rejected|${result.rejected}"
    ).mkString("\n")
