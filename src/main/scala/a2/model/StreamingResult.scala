package a2.model

// ai-assisted: #6 (R)
/** Stores the streaming state and data quality counts. */
case class StreamingResult[A](
                               state: A,
                               accepted: Int,
                               rejected: Int
                             ):

  /** Returns the total number of non-blank data records. */
  def read: Int = accepted + rejected
