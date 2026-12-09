package a2.io
// import all accessible members from model package
import a2.model.*
import scala.io.Source
import scala.util.Using
import scala.util.Try

/** Provides methods for loading and validating CSV records. */
object CsvLoader:
  /** Converts a field into a valid finite Double. */
  def parseNumber(column: String, value: String): Either[ParseError, Double] =
    value.trim.toDoubleOption match
      case Some(number) if number.isFinite => Right(number)
      case _ => Left(InvalidNumber(column, value))

  /** Reads the contents of a CSV file safely. */
  def readText(path: String): Try[String] =
    Using(Source.fromFile(path, "UTF-8")) { source =>
      source.mkString
    }
