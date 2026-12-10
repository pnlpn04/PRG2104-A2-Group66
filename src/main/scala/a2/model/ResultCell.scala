package a2.model

/** Different types of values used in the analysis results. */
enum ResultCell:

  /** Stores text values. */
  case Text(value: String)

  /** Stores whole numbers. */
  case WholeNumber(value: Int)

  /** Stores decimal numbers. */
  case Decimal(value: Double)
