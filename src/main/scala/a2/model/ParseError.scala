package a2.model

/** Types of errors found when reading CSV data. */
sealed trait ParseError

/** Wrong number of columns. */
case class WrongColumnCount(expected: Int, actual: Int) extends ParseError

/** Missing or empty required field. */
case class MissingField(column: String) extends ParseError

/** Invalid or non-finite number. */
case class InvalidNumber(column: String, value: String) extends ParseError

/** Record that has already been accepted. */
case class DuplicateRecord(record: String) extends ParseError

/** Invalid CSV record format. */
case class MalformedCsvRecord(record: String) extends ParseError

/** Unable to read the CSV file. */
case class FileReadError(path: String, reason: String) extends ParseError