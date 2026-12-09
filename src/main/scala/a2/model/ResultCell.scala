package a2.model

/** Represents a typed value in an analytical result. */
enum ResultCell:

  /** Represents a textual value. */
  case Text(value: String)

  /** Represents a whole number. */
  case WholeNumber(value: Int)

  /** Represents a decimal number. */
  case Decimal(value: Double)
