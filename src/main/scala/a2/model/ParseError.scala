package a2.model

/** Represents an error encountered during CSV processing. */
sealed trait ParseError

/** Indicates an incorrect number of CSV fields. */
case class WrongColumnCount(expected: Int, actual: Int) extends ParseError

/** Indicates an empty required field. */
case class MissingField(column: String) extends ParseError

/** Indicates an invalid numerical value. */
case class InvalidNumber(column: String, value: String) extends ParseError

/** Indicates an exact duplicate CSV record. */
case class DuplicateRecord(record: String) extends ParseError

/** Indicates a malformed CSV record. */
case class MalformedCsvRecord(record: String) extends ParseError

/** Indicates that a CSV file could not be read. */
case class FileReadError(path: String, reason: String) extends ParseError